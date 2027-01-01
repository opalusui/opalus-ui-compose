package io.github.opalusui

import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.opalusui.i18n.DocsLanguage
import io.github.opalusui.opalus.ui.animation.OpalusMotionCurves
import io.github.opalusui.opalus.ui.animation.OpalusPageTransition
import io.github.opalusui.opalus.ui.animation.OpalusPageTransitions
import io.github.opalusui.opalus.ui.animation.SwipeDirection
import io.github.opalusui.opalus.ui.animation.opalusSpring
import io.github.opalusui.opalus.ui.navigation.HandoffPose
import io.github.opalusui.opalus.ui.navigation.HandoffTarget
import io.github.opalusui.opalus.ui.navigation.LocalOpalusNavigationState
import io.github.opalusui.opalus.ui.navigation.LocalOpalusTransition
import io.github.opalusui.opalus.ui.navigation.OpalusBackGestureEvent
import io.github.opalusui.opalus.ui.navigation.OpalusTransitionEntry
import io.github.opalusui.opalus.ui.navigation.OpalusTransitionHost
import io.github.opalusui.opalus.ui.navigation.excludeSwipeBack
import io.github.opalusui.opalus.ui.navigation.opalusMatchedTransitionSource
import io.github.opalusui.opalus.ui.navigation.opalusSwipeBack
import io.github.opalusui.opalus.ui.navigation.opalusTransition
import io.github.opalusui.opalus.ui.navigation.opalusTransitionClickable
import io.github.opalusui.opalus.ui.navigation.opalusTransitionHandoff
import io.github.opalusui.opalus.ui.navigation.opalusZoomAlignmentTarget
import kotlin.math.roundToInt


// Note: docs/composeResources/font/demo_cjk.ttf is a character-subsetted font; use crisp Latin UI labels in transition demos to guarantee zero missing-glyph boxes.
private fun DocsLanguage.pickSafe(en: String, zh: String, ja: String, ko: String): String = en

private data class DemoPresetSpec(
    val id: String,
    val title: String,
    val group: String,
    val transition: OpalusPageTransition,
    val usesSourceMorph: Boolean = false,
    val gestureHint: (DocsLanguage) -> String,
)

private val allTransitionSpecs: List<DemoPresetSpec> = listOf(
    DemoPresetSpec(
        id = "transitionIosPush",
        title = "Ios.Push",
        group = "iOS",
        transition = OpalusPageTransitions.Ios.Push,
        gestureHint = { it.pickSafe("Swipe right anywhere to go back", "任意位置右滑返回", "どこからでも右スワイプで戻る", "어디서나 오른쪽 스와이프로 뒤로") }
    ),
    DemoPresetSpec(
        id = "transitionIosPushLeadingEdge",
        title = "Ios.PushLeadingEdge",
        group = "iOS",
        transition = OpalusPageTransitions.Ios.PushLeadingEdge,
        gestureHint = { it.pickSafe("Swipe right from the left edge", "从左边缘右滑返回", "左端から右スワイプで戻る", "왼쪽 가장자리에서 오른쪽 스와이프") }
    ),
    DemoPresetSpec(
        id = "transitionIosZoom",
        title = "Ios.Zoom",
        group = "iOS",
        transition = OpalusPageTransitions.Ios.Zoom,
        usesSourceMorph = true,
        gestureHint = { it.pickSafe("Tap a card, then drag down or right to dismiss", "点击卡片展开，下拉或右滑松手回弹", "カードをタップし、下/右ドラッグで閉じる", "카드를 탭한 뒤 아래/오른쪽 드래그로 닫기") }
    ),
    DemoPresetSpec(
        id = "transitionIosFullScreenCover",
        title = "Ios.FullScreenCover",
        group = "iOS",
        transition = OpalusPageTransitions.Ios.FullScreenCover,
        gestureHint = { it.pickSafe("Swipe down to dismiss cover", "下拉关闭全屏覆盖页", "下スワイプでカバーを閉じる", "아래로 스와이프하여 커버 닫기") }
    ),
    DemoPresetSpec(
        id = "transitionM3ContainerTransform",
        title = "Material3.ContainerTransform",
        group = "Material 3",
        transition = OpalusPageTransitions.Material3.ContainerTransform,
        usesSourceMorph = true,
        gestureHint = { it.pickSafe("Tap a card to morph, swipe right to return", "点击卡片形变展开，右滑返回", "カードから変形展開、右スワイプで戻る", "카드를 탭해 변환, 오른쪽 스와이프로 뒤로") }
    ),
    DemoPresetSpec(
        id = "transitionM3SharedAxisX",
        title = "Material3.SharedAxisX",
        group = "Material 3",
        transition = OpalusPageTransitions.Material3.SharedAxisX,
        gestureHint = { it.pickSafe("Horizontal X-axis travel + swipe right back", "水平 X 轴共享位移，支持右滑返回", "X軸水平移動・右スワイプ対応", "X축 수평 이동 · 오른쪽 스와이프 지원") }
    ),
    DemoPresetSpec(
        id = "transitionM3SharedAxisY",
        title = "Material3.SharedAxisY",
        group = "Material 3",
        transition = OpalusPageTransitions.Material3.SharedAxisY,
        gestureHint = { it.pickSafe("Vertical Y-axis travel + swipe right back", "垂直 Y 轴共享位移，支持右滑返回", "Y軸垂直移動・右スワイプ対応", "Y축 수직 이동 · 오른쪽 스와이프 지원") }
    ),
    DemoPresetSpec(
        id = "transitionM3SharedAxisZ",
        title = "Material3.SharedAxisZ",
        group = "Material 3",
        transition = OpalusPageTransitions.Material3.SharedAxisZ,
        gestureHint = { it.pickSafe("Depth Z-axis scale + swipe right back", "Z 轴纵深缩放，支持右滑返回", "Z軸奥行きスケール・右スワイプ対応", "Z축 깊이 스케일 · 오른쪽 스와이프 지원") }
    ),
    DemoPresetSpec(
        id = "transitionM3FadeThrough",
        title = "Material3.FadeThrough",
        group = "Material 3",
        transition = OpalusPageTransitions.Material3.FadeThrough,
        gestureHint = { it.pickSafe("Sequential fade-out then fade-in + scale", "先淡出再放大淡入的顶层切换", "フェードアウト後に拡大フェードイン", "페이드 아웃 후 확대 페이드 인") }
    ),
    DemoPresetSpec(
        id = "transitionM3Fade",
        title = "Material3.Fade",
        group = "Material 3",
        transition = OpalusPageTransitions.Material3.Fade,
        gestureHint = { it.pickSafe("Two-stage Material 3 enter/exit fade", "Material 3 两阶段轻快淡入淡出", "Material 3 の2段階フェード", "Material 3 2단계 페이드") }
    ),
    DemoPresetSpec(
        id = "transitionHorizontalDepthPush",
        title = "HorizontalDepthPush",
        group = "Depth & Utility",
        transition = OpalusPageTransitions.HorizontalDepthPush,
        gestureHint = { it.pickSafe("Parallax + 0.93x recessed depth, swipe right back", "视差 + 0.93x 背景景深，右滑返回", "パララックス＋0.93x背景奥行き、右スワイプ", "패럴랙스 + 0.93x 깊이감, 오른쪽 스와이프") }
    ),
    DemoPresetSpec(
        id = "transitionVerticalDepthPush",
        title = "VerticalDepthPush",
        group = "Depth & Utility",
        transition = OpalusPageTransitions.VerticalDepthPush,
        gestureHint = { it.pickSafe("Bottom sheet depth push, swipe down to dismiss", "底部景深推入，下拉关闭", "下からの奥行きプッシュ、下スワイプで閉じる", "하단 깊이 푸시, 아래로 스와이프하여 닫기") }
    ),
    DemoPresetSpec(
        id = "transitionCardExpansion",
        title = "CardExpansion",
        group = "Depth & Utility",
        transition = OpalusPageTransitions.CardExpansion,
        usesSourceMorph = true,
        gestureHint = { it.pickSafe("Tap a card for spring-bounced expansion", "点击卡片触发弹性卡片展开", "カードをタップしてバウンス展開", "카드를 탭해 탄성 카드 확장") }
    ),
    DemoPresetSpec(
        id = "transitionBlurCrossfade",
        title = "BlurCrossfade",
        group = "Depth & Utility",
        transition = OpalusPageTransitions.BlurCrossfade,
        gestureHint = { it.pickSafe("Soft-focus GPU blur crossfade (12dp / 14dp)", "12dp/14dp 柔焦高斯模糊交叉淡变", "12dp/14dp ソフトフォーカスぼかし切替", "12dp/14dp 소프트 포커스 블러 전환") }
    ),
    DemoPresetSpec(
        id = "transitionVerticalFadeThrough",
        title = "VerticalFadeThrough",
        group = "Depth & Utility",
        transition = OpalusPageTransitions.VerticalFadeThrough,
        gestureHint = { it.pickSafe("Desktop-style subtle vertical 24dp fade-through", "桌面端 24dp 微位移纵向错时淡变", "デスクトップ向け24dp縦フェードスルー", "데스크톱 스타일 24dp 수직 페이드 스루") }
    ),
    DemoPresetSpec(
        id = "transitionCrossfade",
        title = "Crossfade",
        group = "Depth & Utility",
        transition = OpalusPageTransitions.Crossfade,
        gestureHint = { it.pickSafe("280ms linear crossfade", "280ms 简洁透明度交叉淡入淡出", "280ms シンプルなクロスフェード", "280ms 크로스페이드") }
    ),
    DemoPresetSpec(
        id = "transitionNone",
        title = "None",
        group = "Depth & Utility",
        transition = OpalusPageTransitions.None,
        gestureHint = { it.pickSafe("0ms instant cut (no motion)", "0ms 瞬切（无过渡动画）", "0ms 即時切替（アニメーションなし）", "0ms 즉시 전환 (애니메이션 없음)") }
    ),
)

private val demoCardGradients = listOf(
    listOf(Color(0xFF2563EB), Color(0xFF06B6D4)),
    listOf(Color(0xFF7C3AED), Color(0xFFEC4899)),
    listOf(Color(0xFF059669), Color(0xFF10B981)),
    listOf(Color(0xFFEA580C), Color(0xFFF59E0B)),
)

@Composable
internal fun TransitionLiveDemo(
    id: String,
    lang: DocsLanguage,
    isDark: Boolean,
    onToggleDark: () -> Unit,
) {
    when (id) {
        "transitionOverview" -> TransitionOverviewPlayground(lang, isDark, onToggleDark)
        "transitionCustomDsl" -> CustomDslPlayground(lang, isDark, onToggleDark)
        "transitionGestures" -> GesturesDemoPlayground(lang, isDark, onToggleDark)
        "transitionHandoff" -> HandoffDemoPlayground(lang, isDark, onToggleDark)
        "transitionDynamicSpec" -> DynamicSpecDemoPlayground(lang, isDark, onToggleDark)
        else -> {
            val spec = allTransitionSpecs.firstOrNull { it.id == id } ?: allTransitionSpecs.first()
            SingleTransitionDemo(spec, lang, isDark, onToggleDark)
        }
    }
}

@Composable
private fun DemoHeaderBar(
    title: String,
    slowMo: Boolean,
    onToggleSlowMo: () -> Unit,
    isDark: Boolean,
    onToggleDark: () -> Unit,
    lang: DocsLanguage,
    extra: (@Composable () -> Unit)? = null,
) {
    val surface = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    val onSurface = MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(surface)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        extra?.invoke()
        DemoPillToggle(
            label = if (slowMo) "3×" else "1×",
            active = slowMo,
            onClick = onToggleSlowMo,
        )
        DemoPillToggle(
            label = if (isDark) lang.pickSafe("Dark", "暗色", "暗", "다크") else lang.pickSafe("Light", "亮色", "明", "라이트"),
            active = isDark,
            onClick = onToggleDark,
        )
    }
}

@Composable
private fun DemoPillToggle(label: String, active: Boolean, onClick: () -> Unit) {
    val bg = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val fg = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = fg)
    }
}

@Composable
private fun TelemetryBadge(lang: DocsLanguage) {
    val navState = LocalOpalusNavigationState.current
    val top = navState?.top
    val phase = top?.phase?.name ?: "Idle"
    val progress = ((top?.progress ?: 1f) * 100).roundToInt()
    val depth = navState?.depth ?: 1
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Black.copy(alpha = 0.62f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Text(
            text = "${lang.pickSafe("Depth", "栈深", "深さ", "깊이")}:$depth · $phase · ${progress}%",
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

private data class SimpleRoute(val index: Int, val cardId: Int = 0)

@Composable
private fun SingleTransitionDemo(
    spec: DemoPresetSpec,
    lang: DocsLanguage,
    isDark: Boolean,
    onToggleDark: () -> Unit,
) {
    var slowMo by remember { mutableStateOf(false) }
    val stack = remember(spec.id) { mutableStateListOf(SimpleRoute(0)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        DemoHeaderBar(
            title = spec.title,
            slowMo = slowMo,
            onToggleSlowMo = { slowMo = !slowMo },
            isDark = isDark,
            onToggleDark = onToggleDark,
            lang = lang,
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(10.dp)
                .clip(RoundedCornerShape(18.dp))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
        ) {
            val entries = stack.map { route ->
                OpalusTransitionEntry(
                    key = route,
                    contentKey = route,
                    transition = spec.transition,
                    sourceId = if (spec.usesSourceMorph && route.index > 0) "card-${route.cardId}" else null,
                ) {
                    if (route.index == 0) {
                        RootDemoPage(
                            spec = spec,
                            lang = lang,
                            onOpen = { cardIdx -> stack.add(SimpleRoute(1, cardIdx)) },
                        )
                    } else {
                        DetailDemoPage(
                            route = route,
                            spec = spec,
                            lang = lang,
                            onPushMore = { stack.add(SimpleRoute(route.index + 1, (route.cardId + 1) % 4)) },
                            onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                        )
                    }
                }
            }

            OpalusTransitionHost(
                entries = entries,
                onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                transition = spec.transition,
                durationScale = if (slowMo) 3f else 1f,
                modifier = Modifier
                    .fillMaxSize()
                    .opalusSwipeBack(),
            )
        }
    }
}

@Composable
private fun RootDemoPage(
    spec: DemoPresetSpec,
    lang: DocsLanguage,
    onOpen: (Int) -> Unit,
) {
    val bg = MaterialTheme.colorScheme.surface
    val onBg = MaterialTheme.colorScheme.onSurface
    Box(Modifier.fillMaxSize().background(bg)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = spec.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = onBg,
                    )
                    Text(
                        text = spec.gestureHint(lang),
                        fontSize = 12.sp,
                        color = onBg.copy(alpha = 0.68f),
                    )
                }
                TelemetryBadge(lang)
            }

            if (spec.usesSourceMorph) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    for (row in 0..1) {
                        Row(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            for (col in 0..1) {
                                val idx = row * 2 + col
                                val grad = demoCardGradients[idx]
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .opalusMatchedTransitionSource(
                                            id = "card-$idx",
                                            cornerRadius = 16.dp,
                                            containerColor = grad.first(),
                                        )
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Brush.linearGradient(grad))
                                        .opalusTransitionClickable { onOpen(idx) }
                                        .padding(12.dp),
                                    contentAlignment = Alignment.BottomStart,
                                ) {
                                    Column {
                                        Text(
                                            text = lang.pickSafe("Card #${idx + 1}", "卡片 #${idx + 1}", "カード #${idx + 1}", "카드 #${idx + 1}"),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                        )
                                        Text(
                                            text = lang.pickSafe("Tap to expand", "点击展开", "タップして展開", "탭하여 확장"),
                                            color = Color.White.copy(alpha = 0.82f),
                                            fontSize = 11.sp,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                val grad = demoCardGradients[0]
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(grad))
                        .padding(18.dp),
                    contentAlignment = Alignment.BottomStart,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = lang.pickSafe("Root Screen", "根页面", "ルート画面", "루트 화면"),
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = lang.pickSafe(
                                "Press Push to launch a detail route with ${spec.title}. Toggle 3× to inspect the curve in slow motion.",
                                "点击推入以 ${spec.title} 打开详情页，可切换 3× 慢动作观察完整曲线。",
                                "プッシュで ${spec.title} の遷移を体験。3× でスローモーション確認できます。",
                                "푸시를 눌러 ${spec.title} 전환을 확인하고 3×로 슬로모션을 살펴보세요."
                            ),
                            color = Color.White.copy(alpha = 0.88f),
                            fontSize = 12.sp,
                        )
                        Button(
                            onClick = { onOpen(0) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color(0xFF1E3A8A),
                            ),
                        ) {
                            Text(lang.pickSafe("Push Detail ->", "推入详情页 ->", "詳細へプッシュ ->", "상세 화면 푸시 ->"))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailDemoPage(
    route: SimpleRoute,
    spec: DemoPresetSpec,
    lang: DocsLanguage,
    onPushMore: () -> Unit,
    onBack: () -> Unit,
) {
    val grad = demoCardGradients[route.cardId % demoCardGradients.size]
    val bg = MaterialTheme.colorScheme.surface
    val onBg = MaterialTheme.colorScheme.onSurface
    val transitionState = LocalOpalusTransition.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
                .then(if (spec.usesSourceMorph) Modifier.opalusZoomAlignmentTarget() else Modifier)
                .background(Brush.linearGradient(grad))
                .padding(16.dp),
        ) {
            Row(
                Modifier.fillMaxWidth().align(Alignment.TopStart),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.28f))
                        .clickable(onClick = onBack)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = lang.pickSafe("<- Back", "<- 返回", "<- 戻る", "<- 뒤로"),
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                TelemetryBadge(lang)
            }
            Column(Modifier.align(Alignment.BottomStart)) {
                Text(
                    text = "${lang.pickSafe("Detail", "详情页", "詳細", "상세")} #${route.index}",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "${spec.title} · progress = ${((transitionState?.progress ?: 1f) * 100).roundToInt()}%",
                    color = Color.White.copy(alpha = 0.86f),
                    fontSize = 11.sp,
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = spec.gestureHint(lang),
                color = onBg.copy(alpha = 0.78f),
                fontSize = 13.sp,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) {
                    Text(lang.pickSafe("Pop Back", "返回上一页", "戻る", "뒤로 가기"))
                }
                if (route.index < 3) {
                    Button(onClick = onPushMore, modifier = Modifier.weight(1f)) {
                        Text(lang.pickSafe("Push #${route.index + 1}", "再推入 #${route.index + 1}", "さらに #${route.index + 1}", "추가 푸시 #${route.index + 1}"))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TransitionOverviewPlayground(
    lang: DocsLanguage,
    isDark: Boolean,
    onToggleDark: () -> Unit,
) {
    var selectedIdx by remember { mutableIntStateOf(0) }
    var slowMo by remember { mutableStateOf(false) }
    val spec = allTransitionSpecs[selectedIdx]
    val stack = remember { mutableStateListOf(SimpleRoute(0)) }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        DemoHeaderBar(
            title = lang.pickSafe("All 17 Transitions Playground", "全 17 种转场动画实机对比", "全17種トランジション実機デモ", "전체 17종 트랜지션 실시간 데모"),
            slowMo = slowMo,
            onToggleSlowMo = { slowMo = !slowMo },
            isDark = isDark,
            onToggleDark = onToggleDark,
            lang = lang,
        )
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            allTransitionSpecs.forEachIndexed { idx, item ->
                DemoPillToggle(
                    label = item.title,
                    active = idx == selectedIdx,
                    onClick = {
                        selectedIdx = idx
                        while (stack.size > 1) stack.removeAt(stack.lastIndex)
                    },
                )
            }
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(18.dp))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
        ) {
            val entries = stack.map { route ->
                OpalusTransitionEntry(
                    key = route,
                    contentKey = route,
                    transition = spec.transition,
                    sourceId = if (spec.usesSourceMorph && route.index > 0) "card-${route.cardId}" else null,
                ) {
                    if (route.index == 0) {
                        RootDemoPage(spec, lang) { cardIdx -> stack.add(SimpleRoute(1, cardIdx)) }
                    } else {
                        DetailDemoPage(
                            route = route,
                            spec = spec,
                            lang = lang,
                            onPushMore = { stack.add(SimpleRoute(route.index + 1, (route.cardId + 1) % 4)) },
                            onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                        )
                    }
                }
            }
            OpalusTransitionHost(
                entries = entries,
                onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                transition = spec.transition,
                durationScale = if (slowMo) 3f else 1f,
                modifier = Modifier.fillMaxSize().opalusSwipeBack(),
            )
        }
    }
}

@Composable
private fun CustomDslPlayground(
    lang: DocsLanguage,
    isDark: Boolean,
    onToggleDark: () -> Unit,
) {
    var slowMo by remember { mutableStateOf(false) }
    var recipeIdx by remember { mutableIntStateOf(0) }
    val stack = remember { mutableStateListOf(SimpleRoute(0)) }

    val recipes = remember {
        listOf(
            "Tilt Reveal" to opalusTransition {
                motion = opalusSpring(durationMillis = 460, bounce = 0.08)
                exitMotion = opalusSpring(durationMillis = 380, bounce = 0.0)
                foreground {
                    val t = 1f - progress
                    translationX = width * 0.85f * t
                    rotationZ = 9f * t
                    scale = 1f - 0.12f * t
                    cornerRadius = (28f * t).dp
                }
                background {
                    scale = 1f - 0.06f * coveredProgress
                    alpha = 1f - 0.22f * coveredProgress
                    blur = (6f * coveredProgress).dp
                }
                gesture {
                    direction = SwipeDirection.End
                    threshold = 0.30f
                }
            },
            "3D Flip" to opalusTransition {
                motion = tween(480, easing = OpalusMotionCurves.IosPush)
                foreground {
                    val t = 1f - progress
                    rotationY = 90f * t
                    alpha = if (progress < 0.5f) 0f else ((progress - 0.5f) * 2f)
                    scale = 0.92f + 0.08f * progress
                }
                background {
                    rotationY = -90f * coveredProgress
                    alpha = if (coveredProgress > 0.5f) 0f else (1f - coveredProgress * 2f)
                    scale = 1f - 0.08f * coveredProgress
                }
                gesture {
                    direction = SwipeDirection.End
                    threshold = 0.35f
                }
            },
            "Blur Curtain" to opalusTransition {
                motion = opalusSpring(durationMillis = 440, bounce = 0.05)
                opaque = false
                foreground {
                    val t = 1f - progress
                    translationY = height * 0.35f * t
                    scale = 0.94f + 0.06f * progress
                    alpha = progress
                    cornerRadius = (24f * t).dp
                }
                background {
                    blur = (14f * coveredProgress).dp
                    scale = 1f - 0.04f * coveredProgress
                }
                gesture {
                    direction = SwipeDirection.Down
                    threshold = 0.25f
                }
            },
        )
    }

    val currentName = recipes[recipeIdx].first
    val currentTransition = recipes[recipeIdx].second

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        DemoHeaderBar(
            title = "opalusTransition { ... } · $currentName",
            slowMo = slowMo,
            onToggleSlowMo = { slowMo = !slowMo },
            isDark = isDark,
            onToggleDark = onToggleDark,
            lang = lang,
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            recipes.forEachIndexed { idx, (name, _) ->
                DemoPillToggle(
                    label = name,
                    active = idx == recipeIdx,
                    onClick = {
                        recipeIdx = idx
                        while (stack.size > 1) stack.removeAt(stack.lastIndex)
                    },
                )
            }
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(10.dp)
                .clip(RoundedCornerShape(18.dp))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
        ) {
            val spec = DemoPresetSpec(
                id = "custom-$recipeIdx",
                title = "Custom: $currentName",
                group = "Custom DSL",
                transition = currentTransition,
                gestureHint = {
                    if (recipeIdx == 2) {
                        it.pickSafe("Swipe down to dismiss Blur Curtain", "下拉关闭模糊幕布", "下スワイプで閉じる", "아래로 스와이프하여 닫기")
                    } else {
                        it.pickSafe("Swipe right to interrupt or dismiss", "右滑实时打断或返回", "右スワイプで中断・戻る", "오른쪽 스와이프로 중단/뒤로")
                    }
                },
            )
            val entries = stack.map { route ->
                OpalusTransitionEntry(
                    key = route,
                    contentKey = route,
                    transition = currentTransition,
                ) {
                    if (route.index == 0) {
                        RootDemoPage(spec, lang) { stack.add(SimpleRoute(1, recipeIdx)) }
                    } else {
                        DetailDemoPage(
                            route = route,
                            spec = spec,
                            lang = lang,
                            onPushMore = { stack.add(SimpleRoute(route.index + 1, (route.cardId + 1) % 4)) },
                            onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                        )
                    }
                }
            }
            OpalusTransitionHost(
                entries = entries,
                onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                transition = currentTransition,
                durationScale = if (slowMo) 3f else 1f,
                modifier = Modifier.fillMaxSize().opalusSwipeBack(),
            )
        }
    }
}

@Composable
private fun GesturesDemoPlayground(
    lang: DocsLanguage,
    isDark: Boolean,
    onToggleDark: () -> Unit,
) {
    var slowMo by remember { mutableStateOf(false) }
    var vetoDismiss by remember { mutableStateOf(false) }
    var sliderVal by remember { mutableFloatStateOf(0.5f) }
    var lastEvent by remember { mutableStateOf("Idle") }
    val stack = remember { mutableStateListOf(SimpleRoute(0), SimpleRoute(1, 1)) }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        DemoHeaderBar(
            title = lang.pickSafe("Interactive Gestures & Veto", "交互手势、排除区与拦截", "ジェスチャー制御・除外・拒否", "인터랙티브 제스처 · 제외 · 거부"),
            slowMo = slowMo,
            onToggleSlowMo = { slowMo = !slowMo },
            isDark = isDark,
            onToggleDark = onToggleDark,
            lang = lang,
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(10.dp)
                .clip(RoundedCornerShape(18.dp))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
        ) {
            val entries = stack.map { route ->
                OpalusTransitionEntry(
                    key = route,
                    contentKey = route,
                    transition = OpalusPageTransitions.Ios.Push,
                ) {
                    if (route.index == 0) {
                        Box(
                            Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface).padding(18.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    lang.pickSafe("Dismissed! Last event: $lastEvent", "已返回根页！最近事件：$lastEvent", "戻りました！最新イベント：$lastEvent", "뒤로 이동됨! 최근 이벤트: $lastEvent"),
                                    fontSize = 13.sp,
                                )
                                Button(onClick = { stack.add(SimpleRoute(1, 1)) }) {
                                    Text(lang.pickSafe("Re-open Gesture Page", "重新打开手势页", "ジェスチャー画面を再度開く", "제스처 페이지 다시 열기"))
                                }
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.surface)
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    lang.pickSafe("Swipe Right Anywhere", "任意区域右滑测试", "どこからでも右スワイプ", "어디서나 오른쪽 스와이프"),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                )
                                TelemetryBadge(lang)
                            }
                            Text(
                                text = "${lang.pickSafe("Last Event", "最近事件", "最新イベント", "최근 이벤트")}: $lastEvent",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium,
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    lang.pickSafe("Veto in WillCommit (event.cancel())", "在 WillCommit 中拦截返回", "WillCommit で拒否する", "WillCommit에서 뒤로 거부"),
                                    fontSize = 12.sp,
                                )
                                Switch(checked = vetoDismiss, onCheckedChange = { vetoDismiss = it })
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
                                    .excludeSwipeBack()
                                    .padding(12.dp),
                            ) {
                                Text(
                                    lang.pickSafe("Modifier.excludeSwipeBack() Zone", "Modifier.excludeSwipeBack() 排除区", "Modifier.excludeSwipeBack() 除外エリア", "Modifier.excludeSwipeBack() 제외 영역"),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Slider(value = sliderVal, onValueChange = { sliderVal = it })
                            }
                        }
                    }
                }
            }
            OpalusTransitionHost(
                entries = entries,
                onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                transition = OpalusPageTransitions.Ios.Push,
                durationScale = if (slowMo) 3f else 1f,
                onGestureEvent = { ev ->
                    lastEvent = when (ev) {
                        is OpalusBackGestureEvent.Started -> "Started (${(ev.progress * 100).roundToInt()}%)"
                        is OpalusBackGestureEvent.ThresholdReached -> "ThresholdReached"
                        is OpalusBackGestureEvent.ThresholdRetreated -> "ThresholdRetreated"
                        is OpalusBackGestureEvent.WillCommit -> {
                            if (vetoDismiss) {
                                ev.cancel()
                                "WillCommit -> VETOED!"
                            } else {
                                "WillCommit (${ev.velocityDpPerSecond.roundToInt()} dp/s)"
                            }
                        }
                        is OpalusBackGestureEvent.WillCancel -> "WillCancel"
                    }
                },
                modifier = Modifier.fillMaxSize().opalusSwipeBack(),
            )
        }
    }
}

@Composable
private fun HandoffDemoPlayground(
    lang: DocsLanguage,
    isDark: Boolean,
    onToggleDark: () -> Unit,
) {
    var slowMo by remember { mutableStateOf(false) }
    var docked by remember { mutableStateOf(false) }
    val stack = remember { mutableStateListOf(SimpleRoute(0), SimpleRoute(1, 2)) }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        DemoHeaderBar(
            title = "Modifier.opalusTransitionHandoff",
            slowMo = slowMo,
            onToggleSlowMo = { slowMo = !slowMo },
            isDark = isDark,
            onToggleDark = onToggleDark,
            lang = lang,
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(10.dp)
                .clip(RoundedCornerShape(18.dp))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
        ) {
            val entries = stack.map { route ->
                OpalusTransitionEntry(
                    key = route,
                    contentKey = route,
                    transition = OpalusPageTransitions.Ios.FullScreenCover,
                ) {
                    if (route.index == 0) {
                        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface).padding(16.dp)) {
                            Column(
                                Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    lang.pickSafe("Main Feed", "主页面", "メイン画面", "메인 화면"),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                )
                                Button(onClick = {
                                    docked = false
                                    stack.add(SimpleRoute(1, 2))
                                }) {
                                    Text(lang.pickSafe("Open Video Player", "打开播放器页", "プレーヤーを開く", "플레이어 열기"))
                                }
                            }
                            if (docked) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(width = 132.dp, height = 82.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Brush.linearGradient(demoCardGradients[2]))
                                        .clickable {
                                            docked = false
                                            stack.add(SimpleRoute(1, 2))
                                        }
                                        .padding(10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        lang.pickSafe("PiP Docked\nTap to expand", "已交接为画中画\n点击恢复", "PiP ドック済\nタップで拡大", "PiP 도킹됨\n탭하여 복원"),
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.linearGradient(demoCardGradients[2]))
                                .padding(18.dp),
                        ) {
                            Column(
                                Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    lang.pickSafe("Drag Down to Dock into PiP", "向下拖拽交接为悬浮画中画", "下にドラッグして PiP へハンドオフ", "아래로 드래그해 PiP로 핸드오프"),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                )
                                Text(
                                    lang.pickSafe(
                                        "Release past 90px to fly into the bottom-right PiP slot with cubic Hermite velocity inheritance.",
                                        "下拉超过 90px 松手后，将以三次 Hermite 曲线继承手势速度飞入右下角画中画。",
                                        "90px 以上下にドラッグして離すと、速度を継承して右下 PiP へ飛行します。",
                                        "90px 이상 아래로 드래그해 놓으면 속도를 이어받아 우하단 PiP로 이동합니다."
                                    ),
                                    color = Color.White.copy(alpha = 0.88f),
                                    fontSize = 12.sp,
                                )
                            }
                        }
                    }
                }
            }

            OpalusTransitionHost(
                entries = entries,
                onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                transition = OpalusPageTransitions.Ios.FullScreenCover,
                durationScale = if (slowMo) 3f else 1f,
                modifier = Modifier
                    .fillMaxSize()
                    .opalusTransitionHandoff(
                        claim = { drag -> drag.displacement.y > 0f && drag.displacement.y > kotlin.math.abs(drag.displacement.x) },
                        drag = { drag ->
                            val frac = (drag.displacement.y / drag.hostSize.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                            HandoffPose(
                                offset = Offset(drag.displacement.x * 0.45f, drag.displacement.y),
                                scale = (1f - frac * 0.55f).coerceIn(0.35f, 1f),
                                alpha = 1f,
                            )
                        },
                        release = { drag ->
                            if (drag.displacement.y > 90f) {
                                HandoffTarget(
                                    pose = HandoffPose(
                                        offset = Offset(drag.hostSize.width * 0.28f, drag.hostSize.height * 0.30f),
                                        scale = 0.36f,
                                        alpha = 0.9f,
                                    ),
                                    durationMillis = 260,
                                    inheritVelocity = true,
                                    onReached = {
                                        docked = true
                                        if (stack.size > 1) stack.removeAt(stack.lastIndex)
                                    },
                                )
                            } else {
                                null
                            }
                        },
                    )
                    .opalusSwipeBack(),
            )
        }
    }
}

private enum class DynamicDemoRoute { Home, Feed, Settings, Modal }

@Composable
private fun DynamicSpecDemoPlayground(
    lang: DocsLanguage,
    isDark: Boolean,
    onToggleDark: () -> Unit,
) {
    var slowMo by remember { mutableStateOf(false) }
    val stack = remember { mutableStateListOf(DynamicDemoRoute.Home) }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        DemoHeaderBar(
            title = "transitionSpec = { from, to -> ... }",
            slowMo = slowMo,
            onToggleSlowMo = { slowMo = !slowMo },
            isDark = isDark,
            onToggleDark = onToggleDark,
            lang = lang,
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(10.dp)
                .clip(RoundedCornerShape(18.dp))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
        ) {
            val entries = stack.map { route ->
                OpalusTransitionEntry(key = route, contentKey = route) {
                    val idx = route.ordinal
                    val grad = demoCardGradients[idx % demoCardGradients.size]
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(route.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            TelemetryBadge(lang)
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Brush.linearGradient(grad))
                                .padding(14.dp),
                            contentAlignment = Alignment.BottomStart,
                        ) {
                            Text(
                                text = when (route) {
                                    DynamicDemoRoute.Home -> lang.pickSafe("Home -> Feed: Ios.Push\nHome -> Settings: SharedAxisZ\nAny -> Modal: VerticalDepthPush", "Home -> Feed: Ios.Push\nHome -> Settings: SharedAxisZ\n任意 -> Modal: VerticalDepthPush", "Home -> Feed: Ios.Push\nHome -> Settings: SharedAxisZ\n任意 -> Modal: VerticalDepthPush", "Home -> Feed: Ios.Push\nHome -> Settings: SharedAxisZ\n임의 -> Modal: VerticalDepthPush")
                                    DynamicDemoRoute.Feed -> "Arrived via Ios.Push"
                                    DynamicDemoRoute.Settings -> "Arrived via Material3.SharedAxisZ"
                                    DynamicDemoRoute.Modal -> "Arrived via VerticalDepthPush (swipe down)"
                                },
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (stack.size > 1) {
                                OutlinedButton(onClick = { stack.removeAt(stack.lastIndex) }) {
                                    Text(lang.pickSafe("Back", "返回", "戻る", "뒤로"))
                                }
                            }
                            if (route == DynamicDemoRoute.Home) {
                                Button(onClick = { stack.add(DynamicDemoRoute.Feed) }) { Text("Feed") }
                                Button(onClick = { stack.add(DynamicDemoRoute.Settings) }) { Text("Settings") }
                            }
                            if (route != DynamicDemoRoute.Modal) {
                                Button(onClick = { stack.add(DynamicDemoRoute.Modal) }) { Text("Modal") }
                            }
                        }
                    }
                }
            }

            OpalusTransitionHost(
                entries = entries,
                onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                transition = OpalusPageTransitions.Ios.Push,
                transitionSpec = { _, to ->
                    when (to) {
                        DynamicDemoRoute.Settings -> OpalusPageTransitions.Material3.SharedAxisZ
                        DynamicDemoRoute.Modal -> OpalusPageTransitions.VerticalDepthPush
                        else -> OpalusPageTransitions.Ios.Push
                    }
                },
                durationScale = if (slowMo) 3f else 1f,
                modifier = Modifier.fillMaxSize().opalusSwipeBack(),
            )
        }
    }
}
