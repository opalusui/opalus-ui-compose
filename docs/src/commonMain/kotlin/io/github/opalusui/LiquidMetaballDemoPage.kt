package io.github.opalusui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.backdrops.emptyBackdrop
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidRenderQuality
import com.kyant.shapes.Capsule
import io.github.opalusui.opalus.ui.liquid.CurvedCapsule
import io.github.opalusui.i18n.l10n
import io.github.opalusui.opalus.ui.liquid.LiquidMetaballContainer
import io.github.opalusui.opalus.ui.liquid.LiquidMetaballDefaults
import io.github.opalusui.opalus.ui.liquid.LiquidMetaballEvents
import io.github.opalusui.opalus.ui.liquid.LiquidTabBar
import io.github.opalusui.opalus.ui.liquid.LiquidTabBarDefaults
import io.github.opalusui.opalus.ui.liquid.LiquidTabItem
import io.github.opalusui.opalus.ui.liquid.liquidMetaball
import io.github.opalusui.opalus.ui.liquid.liquidMetaballHost
import io.github.opalusui.opalus.ui.liquid.rememberLiquidMetaballGroupState
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun LiquidMetaballDemoPage(isDarkTheme: Boolean) {
    val density = LocalDensity.current

    // 全局光学与物理交互调参
    var spacingDp by remember { mutableStateOf(28f) }
    var bridgeStrength by remember { mutableStateOf(0.74f) }
    var overlapDamping by remember { mutableStateOf(true) }
    var chromaticAberration by remember { mutableStateOf(false) }
    var adaptiveLuminance by remember { mutableStateOf(true) }

    val sharedColors = LiquidMetaballDefaults.colors(isDark = isDarkTheme)
    val sharedOptics = LiquidMetaballDefaults.optics(
        isDark = isDarkTheme,
        chromaticAberration = chromaticAberration,
        adaptiveLuminance = adaptiveLuminance
    )
    val sharedPhysics = LiquidMetaballDefaults.physics(
        bridgeStrength = bridgeStrength,
        overlapDamping = if (overlapDamping) 1.0f else 0.0f
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isMobile = maxWidth < 768.dp
        val pagePadding = if (isMobile) 16.dp else 32.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(pagePadding),
            verticalArrangement = Arrangement.spacedBy(if (isMobile) 20.dp else 28.dp)
        ) {
            M3SectionHeader(
                title = l10n(
                    en = "Liquid Metaball Group",
                    zh = "Liquid Metaball 流体融球引擎",
                    ja = "Liquid Metaball グループ",
                    ko = "Liquid Metaball 그룹"
                ),
                subtitle = l10n(
                    en = "iOS 27 GlassEffectContainer-aligned fluid droplet fusion via State & Modifier registration. Supports order-independent SDF smooth-union, anti-bloat normal gating, optical refraction across liquid bridges, and seamless LiquidTabBar integration.",
                    zh = "对齐 iOS 27 GlassEffectContainer 的流体液滴融合引擎，通过 State & Modifier 注册实现顺序无关 SDF 平滑并集、液桥光学折射与无缝融球集成。",
                    ja = "iOS 27 GlassEffectContainer 準拠の液滴融合エンジン。State＆Modifier 登録で順序非依存 SDF スムーズ合成と液橋屈折を実現。",
                    ko = "iOS 27 GlassEffectContainer 기준의 액적 융합 엔진. State & Modifier 등록으로 순서 독립적 SDF 스무스 유니온과 브릿지 굴절을 구현합니다."
                ),
                badge = l10n("iOS 27 Metaball", "iOS 27 融球", "iOS 27 メタボール", "iOS 27 메타볼")
            )

            // =========================================================================
            // Demo 1: Interactive Free-Drag Metaball Playground + Union Group Isolation
            // =========================================================================
            var lastMergeEvent by remember { mutableStateOf("Drag droplets close to fuse") }
            val dragGroupState = rememberLiquidMetaballGroupState(
                spacing = spacingDp.dp,
                colors = sharedColors,
                optics = sharedOptics,
                physics = sharedPhysics,
                events = remember {
                    LiquidMetaballEvents(
                        onMerged = { a, b -> lastMergeEvent = "onMerged($a ↔ $b)" },
                        onSeparated = { a, b -> lastMergeEvent = "onSeparated($a ↔ $b)" }
                    )
                }
            )
            val playgroundBackdrop = if (LocalLiquidRenderQuality.current.usesBackdrop) rememberLayerBackdrop() else null

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(if (isMobile) 18.dp else 24.dp)) {
                    Text(
                        text = "Demo 1: Free-Drag Fluid Droplets & Union Group Isolation",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Drag the glass shapes around! Alpha group members (Capsule, Circle, Cyan Pill) melt together when within spacing distance, while the Purple Iso droplet (different unionId) stays optically isolated.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // 实时参数条
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Merge Spacing: ${spacingDp.roundToInt()}.dp",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                DocsSlider(
                                    value = spacingDp,
                                    onValueChange = { spacingDp = it },
                                    valueRange = 0f..56f
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Bridge Strength: ${((bridgeStrength * 100).roundToInt() / 100f)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                DocsSlider(
                                    value = bridgeStrength,
                                    onValueChange = { bridgeStrength = it },
                                    valueRange = 0.25f..1.15f
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Anti-Bloat Gate",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Switch(
                                    checked = overlapDamping,
                                    onCheckedChange = { overlapDamping = it }
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Chromatic Aberration",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Switch(
                                    checked = chromaticAberration,
                                    onCheckedChange = { chromaticAberration = it }
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Adaptive Luminance",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Switch(
                                    checked = adaptiveLuminance,
                                    onCheckedChange = { adaptiveLuminance = it }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    DisableSelection {
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (isMobile) 300.dp else 340.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.surfaceVariant,
                                    RoundedCornerShape(20.dp)
                                )
                        ) {
                            val boxW = with(density) { maxWidth.toPx() }
                            val boxH = with(density) { maxHeight.toPx() }

                            // 1. 炫彩光学折射参照背景层 (录入 playgroundBackdrop)
                            MetaballPlaygroundWallpaper(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .then(if (playgroundBackdrop != null) Modifier.layerBackdrop(playgroundBackdrop) else Modifier)
                            )

                            // 2. 融球宿主层 + 可自由拖拽的子组件
                            var posA by remember(boxW, boxH) {
                                mutableStateOf(Offset(boxW * 0.22f, boxH * 0.42f))
                            }
                            var posB by remember(boxW, boxH) {
                                mutableStateOf(Offset(boxW * 0.46f, boxH * 0.42f))
                            }
                            var posC by remember(boxW, boxH) {
                                mutableStateOf(Offset(boxW * 0.66f, boxH * 0.25f))
                            }
                            var posIso by remember(boxW, boxH) {
                                mutableStateOf(Offset(boxW * 0.72f, boxH * 0.68f))
                            }

                            LiquidMetaballContainer(
                                state = dragGroupState,
                                backdrop = playgroundBackdrop ?: emptyBackdrop(),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                // 水滴 A: 有机胶囊 (unionId = "alpha")
                                Box(
                                    modifier = Modifier
                                        .offset {
                                            IntOffset(
                                                (posA.x - 62.dp.toPx()).roundToInt(),
                                                (posA.y - 28.dp.toPx()).roundToInt()
                                            )
                                        }
                                        .size(width = 124.dp, height = 56.dp)
                                        .liquidMetaball(
                                            state = dragGroupState,
                                            key = "pill_a",
                                            unionId = "alpha",
                                            shape = CurvedCapsule()
                                        )
                                        .pointerInput(Unit) {
                                            detectDragGestures { change, dragAmount ->
                                                change.consume()
                                                posA = Offset(
                                                    (posA.x + dragAmount.x).coerceIn(40f, boxW - 40f),
                                                    (posA.y + dragAmount.y).coerceIn(30f, boxH - 30f)
                                                )
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Alpha Pill",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }

                                // 水滴 B: 圆形水珠 (unionId = "alpha")
                                Box(
                                    modifier = Modifier
                                        .offset {
                                            IntOffset(
                                                (posB.x - 32.dp.toPx()).roundToInt(),
                                                (posB.y - 32.dp.toPx()).roundToInt()
                                            )
                                        }
                                        .size(64.dp)
                                        .liquidMetaball(
                                            state = dragGroupState,
                                            key = "drop_b",
                                            unionId = "alpha",
                                            shape = CircleShape
                                        )
                                        .pointerInput(Unit) {
                                            detectDragGestures { change, dragAmount ->
                                                change.consume()
                                                posB = Offset(
                                                    (posB.x + dragAmount.x).coerceIn(32f, boxW - 32f),
                                                    (posB.y + dragAmount.y).coerceIn(32f, boxH - 32f)
                                                )
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Drop",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }

                                // 水滴 C: 青色圆角胶囊 (unionId = "alpha"，演示融合混色)
                                Box(
                                    modifier = Modifier
                                        .offset {
                                            IntOffset(
                                                (posC.x - 46.dp.toPx()).roundToInt(),
                                                (posC.y - 24.dp.toPx()).roundToInt()
                                            )
                                        }
                                        .size(width = 92.dp, height = 48.dp)
                                        .liquidMetaball(
                                            state = dragGroupState,
                                            key = "cyan_c",
                                            unionId = "alpha",
                                            shape = RoundedCornerShape(16.dp),
                                            tint = Color(0xFF0EA5E9).copy(alpha = 0.34f)
                                        )
                                        .pointerInput(Unit) {
                                            detectDragGestures { change, dragAmount ->
                                                change.consume()
                                                posC = Offset(
                                                    (posC.x + dragAmount.x).coerceIn(40f, boxW - 40f),
                                                    (posC.y + dragAmount.y).coerceIn(28f, boxH - 28f)
                                                )
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Cyan",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }

                                // 水滴 D: 隔离组 (unionId = "beta"，靠近不融合)
                                Box(
                                    modifier = Modifier
                                        .offset {
                                            IntOffset(
                                                (posIso.x - 36.dp.toPx()).roundToInt(),
                                                (posIso.y - 24.dp.toPx()).roundToInt()
                                            )
                                        }
                                        .size(width = 72.dp, height = 48.dp)
                                        .liquidMetaball(
                                            state = dragGroupState,
                                            key = "iso_d",
                                            unionId = "beta",
                                            shape = Capsule(),
                                            tint = Color(0xFFA855F7).copy(alpha = 0.36f),
                                            zIndex = 1f
                                        )
                                        .pointerInput(Unit) {
                                            detectDragGestures { change, dragAmount ->
                                                change.consume()
                                                posIso = Offset(
                                                    (posIso.x + dragAmount.x).coerceIn(36f, boxW - 36f),
                                                    (posIso.y + dragAmount.y).coerceIn(28f, boxH - 28f)
                                                )
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Iso",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    val progressAB = (dragGroupState.mergeProgress("pill_a", "drop_b") * 100f).roundToInt()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Droplets: ${dragGroupState.activeDropletCount} | Clusters: ${dragGroupState.clusterCount} | Merge(Pill, Drop): $progressAB%",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = lastMergeEvent,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // =========================================================================
            // Demo 2: LiquidTabBar + External Search / Action Pill Fusion
            // =========================================================================
            var navSelectedIndex by remember { mutableStateOf(0) }
            val navTabs = remember { listOf("Home", "Explore", "Library") }
            var dockGapDp by remember { mutableStateOf(10f) }
            var searchExpanded by remember { mutableStateOf(false) }

            val animatedGap by animateDpAsState(
                targetValue = dockGapDp.dp,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = 360f)
            )
            val animatedSearchWidth by animateDpAsState(
                targetValue = if (searchExpanded) 136.dp else 58.dp,
                animationSpec = spring(dampingRatio = 0.74f, stiffness = 380f)
            )

            val navGroupState = rememberLiquidMetaballGroupState(
                spacing = spacingDp.dp,
                colors = sharedColors,
                optics = sharedOptics,
                physics = sharedPhysics
            )
            val navBackdrop = if (LocalLiquidRenderQuality.current.usesBackdrop) rememberLayerBackdrop() else null

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(if (isMobile) 18.dp else 24.dp)) {
                    Text(
                        text = "Demo 2: LiquidTabBar + Floating Search Orb Fusion",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Demonstrates the existing LiquidTabBar delegating its 58.dp platter directly via Modifier.liquidMetaball(...) to fuse with a neighboring Search pill while keeping the 3D drag selection droplet fully refractive.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { dockGapDp = 36f },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Separated (36dp)", fontSize = 11.sp)
                        }
                        FilledTonalButton(
                            onClick = { dockGapDp = 12f },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Kissing (12dp)", fontSize = 11.sp)
                        }
                        FilledTonalButton(
                            onClick = { dockGapDp = 2f },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Fused (2dp)", fontSize = 11.sp)
                        }
                        OutlinedButton(
                            onClick = { searchExpanded = !searchExpanded },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = if (searchExpanded) "Collapse Search" else "Expand Search",
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Dock Gap: ${dockGapDp.roundToInt()}.dp (Merge Progress: ${(navGroupState.mergeProgress("navTab", "searchOrb") * 100f).roundToInt()}%)",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    DocsSlider(
                        value = dockGapDp,
                        onValueChange = { dockGapDp = it },
                        valueRange = -4f..48f
                    )

                    DisableSelection {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.surfaceVariant,
                                    RoundedCornerShape(20.dp)
                                )
                        ) {
                            // 背景参照层
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .then(if (navBackdrop != null) Modifier.layerBackdrop(navBackdrop) else Modifier)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                Color(0xFF0F172A),
                                                Color(0xFF1D4ED8),
                                                Color(0xFFEC4899),
                                                Color(0xFFF59E0B)
                                            )
                                        )
                                    )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(20.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "iOS 27 DOCK METABALL BRIDGE",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                    Text(
                                        text = "Try dragging the tab selection droplet across Home / Explore / Library while fused or separated.",
                                        fontSize = 12.sp,
                                        color = Color.White.copy(alpha = 0.78f)
                                    )
                                    Spacer(modifier = Modifier.height(72.dp))
                                }
                            }

                            // 挂载 liquidMetaballHost 的底部 Dock 区域
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .liquidMetaballHost(
                                        state = navGroupState,
                                        backdrop = navBackdrop ?: emptyBackdrop()
                                    )
                                    .padding(horizontal = 16.dp, vertical = 20.dp),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Row(
                                    modifier = Modifier.widthIn(max = 520.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(animatedGap)
                                ) {
                                    LiquidTabBar(
                                        items = navTabs,
                                        selectedTabIndex = { navSelectedIndex },
                                        onTabSelected = { idx, _ -> navSelectedIndex = idx },
                                        backdrop = navBackdrop ?: emptyBackdrop(),
                                        colors = LiquidTabBarDefaults.colors(
                                            isDark = true,
                                            activeItemColor = Color(0xFF60A5FA),
                                            inactiveItemColor = Color.White.copy(alpha = 0.82f)
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .liquidMetaball(
                                                state = navGroupState,
                                                key = "navTab",
                                                unionId = "dock"
                                            ),
                                        inactiveItem = { _, label ->
                                            LiquidTabItem(
                                                label = {
                                                    Text(
                                                        text = label,
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = Color.White.copy(alpha = 0.82f)
                                                    )
                                                }
                                            )
                                        },
                                        activeItem = { _, label ->
                                            LiquidTabItem(
                                                label = {
                                                    Text(
                                                        text = label,
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFF60A5FA)
                                                    )
                                                }
                                            )
                                        }
                                    )

                                    Box(
                                        modifier = Modifier
                                            .size(width = animatedSearchWidth, height = 58.dp)
                                            .liquidMetaball(
                                                state = navGroupState,
                                                key = "searchOrb",
                                                unionId = "dock",
                                                shape = Capsule()
                                            )
                                            .clip(Capsule())
                                            .clickable { searchExpanded = !searchExpanded }
                                            .padding(horizontal = 16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            SearchGlyph(tint = Color.White)
                                            if (searchExpanded) {
                                                Text(
                                                    text = "Search",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // =========================================================================
            // Demo 3: Budding Water Droplet Radial Menu (水滴芽生弹出菜单)
            // =========================================================================
            var menuExpanded by remember { mutableStateOf(false) }
            val burstProgress by animateFloatAsState(
                targetValue = if (menuExpanded) 1f else 0f,
                animationSpec = spring(
                    dampingRatio = 0.72f,
                    stiffness = 110f
                )
            )
            val menuGroupState = rememberLiquidMetaballGroupState(
                spacing = 32.dp,
                colors = sharedColors,
                optics = sharedOptics,
                physics = sharedPhysics
            )
            val menuBackdrop = if (LocalLiquidRenderQuality.current.usesBackdrop) rememberLayerBackdrop() else null

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(if (isMobile) 18.dp else 24.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Demo 3: Budding Water-Drop Action Menu",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Tap the center droplet to peel 3 satellite droplets out with spring physics and surface-tension neck separation.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FilledTonalButton(
                            onClick = { menuExpanded = !menuExpanded },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(if (menuExpanded) "Collapse" else "Pop Droplets", fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(248.dp)
                            .clip(RoundedCornerShape(20.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .then(if (menuBackdrop != null) Modifier.layerBackdrop(menuBackdrop) else Modifier)
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            Color(0xFF14B8A6),
                                            Color(0xFF0F766E),
                                            Color(0xFF090D16)
                                        )
                                    )
                                )
                        )

                        LiquidMetaballContainer(
                            state = menuGroupState,
                            backdrop = menuBackdrop ?: emptyBackdrop(),
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            val radiusPx = with(density) { 90.dp.toPx() }
                            val hubOffsetY = with(density) { 18.dp.toPx() }
                            val angles = listOf(-150f, -90f, -30f)
                            val labels = listOf("Edit", "Share", "Pin")

                            angles.forEachIndexed { idx, deg ->
                                val rad = deg * (kotlin.math.PI.toFloat() / 180f)
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .liquidMetaball(
                                            state = menuGroupState,
                                            key = "sat_$idx",
                                            shape = CircleShape,
                                            offset = {
                                                val dist = radiusPx * burstProgress
                                                Offset(cos(rad) * dist, hubOffsetY + sin(rad) * dist)
                                            },
                                            scale = { (0.35f + 0.65f * burstProgress).coerceAtLeast(0.01f) },
                                            alpha = { (burstProgress * 1.4f).coerceIn(0f, 1f) }
                                        )
                                        .clip(CircleShape)
                                        .clickable(enabled = menuExpanded) { menuExpanded = false },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = labels[idx],
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White.copy(alpha = (burstProgress * 1.5f - 0.35f).coerceIn(0f, 1f))
                                    )
                                }
                            }

                            // 中心主水滴按钮
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .liquidMetaball(
                                        state = menuGroupState,
                                        key = "hub",
                                        shape = CircleShape,
                                        zIndex = 2f,
                                        offset = { Offset(0f, hubOffsetY) }
                                    )
                                    .clip(CircleShape)
                                    .clickable { menuExpanded = !menuExpanded },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (menuExpanded) "×" else "+",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // =========================================================================
            // API Reference Documentation
            // =========================================================================
            M3ClassDocCard(
                className = "rememberLiquidMetaballGroupState & Modifier.liquidMetaballHost",
                kind = "Group State & Host Modifier",
                signature = """@Composable fun rememberLiquidMetaballGroupState(
    spacing: Dp = 24.dp,
    colors: LiquidMetaballColors = LiquidMetaballDefaults.colors(),
    optics: LiquidMetaballOptics = LiquidMetaballDefaults.optics(),
    physics: LiquidMetaballPhysics = LiquidMetaballDefaults.physics(),
    events: LiquidMetaballEvents = LiquidMetaballDefaults.events()
): LiquidMetaballGroupState

fun Modifier.liquidMetaballHost(
    state: LiquidMetaballGroupState,
    backdrop: Backdrop = emptyBackdrop()
): Modifier""",
                description = "Declares a shared metaball group state and attaches the unified optical glass rendering pass to a common ancestor container. The host performs Union-Find spatial clustering so distant droplets render in tight independent layers while nearby droplets within `spacing` form a single C∞ continuous SDF surface with unified refraction, specular rim highlight, inner shadow, and drop shadow.",
                parameters = listOf(
                    ParamItem("spacing", "Dp", "24.dp", "Edge-to-edge distance threshold at which same-union droplets kiss and pull a liquid bridge."),
                    ParamItem("backdrop", "Backdrop", "emptyBackdrop()", "Background LayerBackdrop sampled for live glass blur, lens refraction, and chromatic dispersion."),
                    ParamItem("mergeProgress(a, b)", "Float", "0f..1f", "Reactive helper returning normalized fusion progress between two registered keys."),
                    ParamItem("events", "LiquidMetaballEvents", "Defaults.events()", "Lifecycle callbacks firing onMerged and onSeparated safely post-frame.")
                ),
                codeExample = """val groupState = rememberLiquidMetaballGroupState(spacing = 24.dp)

Box(Modifier.fillMaxSize().liquidMetaballHost(groupState, pageBackdrop)) {
    LiquidTabBar(
        ...,
        modifier = Modifier.liquidMetaball(groupState, key = "nav", unionId = "dock")
    )
    FloatingButton(
        modifier = Modifier.liquidMetaball(groupState, key = "fab", unionId = "dock", shape = CircleShape)
    )
}"""
            )

            M3ClassDocCard(
                className = "Modifier.liquidMetaball",
                kind = "Member Registration Modifier",
                signature = """fun Modifier.liquidMetaball(
    state: LiquidMetaballGroupState,
    key: Any? = null,
    unionId: Any = LiquidMetaballDefaultUnion,
    shape: Shape = Capsule(),
    tint: Color? = null,
    smoothnessScale: Float = 1f,
    zIndex: Float = 0f,
    enabled: Boolean = true,
    offset: (() -> Offset)? = null,
    scale: (() -> Float)? = null,
    alpha: (() -> Float)? = null
): Modifier""",
                description = "Registers any Composable into the metaball group without disturbing its foreground content clarity, touch hit-testing, or accessibility semantics. Supports arbitrary rounded shapes (CircleShape, Capsule, RoundedCornerShape, CurvedCapsule) and automatically delegates to LiquidTabBarPlatter when attached directly to a LiquidTabBar.",
                parameters = listOf(
                    ParamItem("state", "LiquidMetaballGroupState", "Required", "Shared group state driving this droplet."),
                    ParamItem("key", "Any?", "null", "Optional stable identifier for mergeProgress queries and lifecycle events."),
                    ParamItem("unionId", "Any", "DefaultUnion", "Only members sharing the same unionId fuse together; different unionIds stay separate."),
                    ParamItem("shape", "Shape", "Capsule()", "Target geometric SDF profile extracted from corners and CurvedCapsule curvature."),
                    ParamItem("tint", "Color?", "null", "Optional per-droplet glass tint blended smoothly across liquid bridges."),
                    ParamItem("offset / scale / alpha", "(() -> ...)?", "null", "Zero-relayout snapshot lambdas for 120fps drag and budding animations.")
                ),
                codeExample = """Box(
    modifier = Modifier
        .size(56.dp)
        .liquidMetaball(
            state = groupState,
            key = "bubble",
            shape = CircleShape,
            tint = Color(0xFF0EA5E9).copy(alpha = 0.34f),
            offset = { dragOffset }
        )
)"""
            )
        }
    }
}

@Composable
private fun MetaballPlaygroundWallpaper(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                listOf(
                    Color(0xFF0B1120),
                    Color(0xFF1E1B4B),
                    Color(0xFF0F766E)
                )
            )
        )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 36.dp.toPx()
            var x = 0f
            while (x < size.width) {
                drawLine(
                    color = Color.White.copy(alpha = 0.08f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1f
                )
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(
                    color = Color.White.copy(alpha = 0.08f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
                y += step
            }
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFF43F5E).copy(alpha = 0.72f), Color.Transparent),
                    center = Offset(size.width * 0.28f, size.height * 0.45f),
                    radius = size.minDimension * 0.45f
                ),
                radius = size.minDimension * 0.45f,
                center = Offset(size.width * 0.28f, size.height * 0.45f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF38BDF8).copy(alpha = 0.72f), Color.Transparent),
                    center = Offset(size.width * 0.72f, size.height * 0.48f),
                    radius = size.minDimension * 0.45f
                ),
                radius = size.minDimension * 0.45f,
                center = Offset(size.width * 0.72f, size.height * 0.48f)
            )
        }
    }
}

@Composable
private fun SearchGlyph(
    tint: Color,
    modifier: Modifier = Modifier.size(18.dp)
) {
    Canvas(modifier = modifier) {
        val stroke = 2.dp.toPx()
        val r = size.minDimension * 0.30f
        val c = Offset(size.width * 0.42f, size.height * 0.42f)
        drawCircle(
            color = tint,
            radius = r,
            center = c,
            style = Stroke(width = stroke)
        )
        drawLine(
            color = tint,
            start = Offset(c.x + r * 0.72f, c.y + r * 0.72f),
            end = Offset(size.width * 0.85f, size.height * 0.85f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}
