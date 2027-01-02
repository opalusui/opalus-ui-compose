package io.github.opalusui.playground

import io.github.opalusui.opalus.ui.animation.BackGestureRegion
import io.github.opalusui.opalus.ui.navigation.opalusTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavEntry
import io.github.opalusui.opalus.ui.navigation.LocalOpalusBackGesture
import io.github.opalusui.opalus.ui.adapter.nav3.OpalusNavDisplay
import io.github.opalusui.opalus.ui.navigation.excludeSwipeBack
import io.github.opalusui.opalus.ui.navigation.opalusMatchedTransitionSource
import io.github.opalusui.opalus.ui.navigation.opalusSwipeBack
import io.github.opalusui.opalus.ui.animation.OpalusPageTransition
import io.github.opalusui.opalus.ui.animation.OpalusPageTransitions
import io.github.opalusui.opalus.ui.animation.SwipeDirection
import io.github.opalusui.opalus.ui.liquid.controls.LiquidBadge
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButton
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButtonStyle
import io.github.opalusui.opalus.ui.liquid.controls.LiquidGroupBox
import io.github.opalusui.opalus.ui.liquid.controls.LiquidIconButton
import io.github.opalusui.opalus.ui.liquid.controls.LiquidList
import io.github.opalusui.opalus.ui.liquid.controls.LiquidListRow
import io.github.opalusui.opalus.ui.liquid.controls.LiquidProgressView
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSegmentedControl
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSlider
import io.github.opalusui.opalus.ui.liquid.controls.LiquidTextField
import io.github.opalusui.opalus.ui.liquid.controls.LiquidToggle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassSurface
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import kotlin.math.roundToInt

internal enum class TransitionCategory(val label: Language.() -> String) {
    Ios({ invoke("iOS", "iOS", "iOS", "iOS") }),
    CardExpand({ invoke("从卡片展开", "Card Expansion", "カード展開", "카드 확장") }),
    DesktopAndExpressive({ invoke("桌面与表现力", "Desktop & Expressive", "デスクトップ / 表現", "데스크톱 / 표현") }),
    Material3({ invoke("Material 3", "Material 3", "Material 3", "Material 3") }),
}

internal enum class TransitionShowcaseItem(
    val category: TransitionCategory,
    val iconId: Int,
    val accentHex: Long,
    val title: Language.() -> String,
    val apiName: String,
    val specHint: String,
    val transition: OpalusPageTransition,
) {
    // ── iOS ──────────────────────────────────────────────────────────────────
    IosPushLeadingEdge(
        category = TransitionCategory.Ios,
        iconId = 0,
        accentHex = 0xff007aff,
        title = { invoke("横向侧推（仅左边缘）", "Push (Leading Edge)", "横プッシュ（左端）", "가로 푸시 (왼쪽 가장자리)") },
        apiName = "OpalusPageTransitions.Ios.PushLeadingEdge",
        specHint = "20dp edge strip · 53% threshold · 400ms exp",
        transition = OpalusPageTransitions.Ios.PushLeadingEdge.withPlaygroundInterruption(),
    ),
    IosPush(
        category = TransitionCategory.Ios,
        iconId = 0,
        accentHex = 0xff007aff,
        title = { invoke("横向侧推（全屏任意）", "Push (Anywhere)", "横プッシュ（全域）", "가로 푸시 (전체 영역)") },
        apiName = "OpalusPageTransitions.Ios.Push",
        specHint = "Anywhere swipe · adjustable threshold · -30% parallax",
        transition = OpalusPageTransitions.Ios.Push.withPlaygroundInterruption(),
    ),
    Cover(
        category = TransitionCategory.Ios,
        iconId = 6,
        accentHex = 0xff5856d6,
        title = { invoke("全屏覆盖", "Full-Screen Cover", "フルスクリーン", "전체 화면 덮기") },
        apiName = "OpalusPageTransitions.Ios.FullScreenCover",
        specHint = "420ms spring · fade 100%→0% / bg 18%",
        transition = OpalusPageTransitions.Ios.FullScreenCover.withPlaygroundInterruption(),
    ),

    // ── Card Expansion ───────────────────────────────────────────────────────
    CardLift(
        category = TransitionCategory.CardExpand,
        iconId = 1,
        accentHex = 0xffff9500,
        title = { invoke("卡片展开", "Card Expansion", "カードリフト", "카드 리프트") },
        apiName = "OpalusPageTransitions.CardExpansion",
        specHint = "Matched source · Present ζ=0.86 / Page ζ=1.0",
        transition = OpalusPageTransitions.CardExpansion.withPlaygroundInterruption(),
    ),
    CardZoom(
        category = TransitionCategory.CardExpand,
        iconId = 7,
        accentHex = 0xff32ade6,
        title = { invoke("iOS 缩放", "iOS Zoom", "カードズーム", "카드 줌") },
        apiName = "OpalusPageTransitions.Ios.Zoom",
        specHint = "k=361 · fixed background · pan/swipe/carry",
        transition = OpalusPageTransitions.Ios.Zoom.withPlaygroundInterruption(),
    ),
    ContainerTransform(
        category = TransitionCategory.Material3,
        iconId = 11,
        accentHex = 0xff34c759,
        title = { invoke("容器变换", "Container Transform", "コンテナ変換", "컨테이너 변환") },
        apiName = "OpalusPageTransitions.Material3.ContainerTransform",
        specHint = "Matched source · 480ms critically damped",
        transition = OpalusPageTransitions.Material3.ContainerTransform.withPlaygroundInterruption(),
    ),

    // ── Desktop & Expressive ─────────────────────────────────────────────────
    CustomTilt(
        category = TransitionCategory.DesktopAndExpressive,
        iconId = 4,
        accentHex = 0xff6750a4,
        title = { invoke("自定义 · 倾斜展开", "Custom · Tilt In", "カスタム・傾斜", "사용자 지정 · 기울기") },
        apiName = "opalusTransition { foreground { … } }",
        specHint = "360ms in · 240ms out · 30% swipe",
        transition = opalusTransition {
            motion = androidx.compose.animation.core.tween(360)
            exitMotion = androidx.compose.animation.core.tween(240)
            gesture { threshold = 0.30f; interruption = PlaygroundExitTailBlockedInterruption }
            foreground {
                val remaining = 1f - progress
                translationY = height * 0.18f * remaining
                rotationZ = -6f * remaining
                scale = 1f - 0.18f * remaining
                alpha = progress
                cornerRadius = 28.dp * remaining
            }
            background {
                scale = 1f - 0.08f * coveredProgress
                translationY = -height * 0.03f * coveredProgress
            }
        },
    ),
    DesktopVertical(
        category = TransitionCategory.DesktopAndExpressive,
        iconId = 8,
        accentHex = 0xff007aff,
        title = { invoke("纵向错时淡化", "Vertical Fade Through", "デスクトップ縦軸", "데스크톱 수직") },
        apiName = "OpalusPageTransitions.VerticalFadeThrough",
        specHint = "420ms spring · sequential fade + 24dp shift",
        transition = OpalusPageTransitions.VerticalFadeThrough.withPlaygroundInterruption(),
    ),
    DepthPush(
        category = TransitionCategory.DesktopAndExpressive,
        iconId = 2,
        accentHex = 0xffaf52de,
        title = { invoke("横向景深推进", "Horizontal Depth Push", "奥行きプッシュ", "깊이 푸시") },
        apiName = "OpalusPageTransitions.HorizontalDepthPush",
        specHint = "420ms · -12% parallax · 0.93x · 22/26dp",
        transition = OpalusPageTransitions.HorizontalDepthPush.withPlaygroundInterruption(),
    ),
    BottomPush(
        category = TransitionCategory.DesktopAndExpressive,
        iconId = 3,
        accentHex = 0xff5856d6,
        title = { invoke("纵向景深推进", "Vertical Depth Push", "ボトムプッシュ", "하단 푸시") },
        apiName = "OpalusPageTransitions.VerticalDepthPush",
        specHint = "420ms · -22% parallax · 0.96x · 18/26dp",
        transition = OpalusPageTransitions.VerticalDepthPush.withPlaygroundInterruption(),
    ),
    SoftFocus(
        category = TransitionCategory.DesktopAndExpressive,
        iconId = 12,
        accentHex = 0xffff2d55,
        title = { invoke("模糊交叉淡化", "Blur Crossfade", "ソフトフォーカス", "소프트 포커스") },
        apiName = "OpalusPageTransitions.BlurCrossfade",
        specHint = "420ms · 14dp/12dp clamped blur · 1.025x",
        transition = OpalusPageTransitions.BlurCrossfade.withPlaygroundInterruption(),
    ),

    // ── Material 3 ───────────────────────────────────────────────────────────
    MaterialSharedAxisX(
        category = TransitionCategory.Material3,
        iconId = 4,
        accentHex = 0xff008b93,
        title = { invoke("共享轴（X 轴）", "Shared Axis X", "水平共有軸", "가로 공유 축") },
        apiName = "OpalusPageTransitions.Material3.SharedAxisX",
        specHint = "460ms smooth · 36dp · smoothstep fade",
        transition = OpalusPageTransitions.Material3.SharedAxisX.withPlaygroundInterruption(),
    ),
    MaterialSharedAxisY(
        category = TransitionCategory.Material3,
        iconId = 5,
        accentHex = 0xffff3b30,
        title = { invoke("共享轴（Y 轴）", "Shared Axis Y", "垂直共有軸", "세로 공유 축") },
        apiName = "OpalusPageTransitions.Material3.SharedAxisY",
        specHint = "460ms smooth · 36dp · smoothstep fade",
        transition = OpalusPageTransitions.Material3.SharedAxisY.withPlaygroundInterruption(),
    ),
    MaterialSharedAxisZ(
        category = TransitionCategory.Material3,
        iconId = 13,
        accentHex = 0xff5856d6,
        title = { invoke("共享轴（Z 轴）", "Shared Axis Z", "Z軸共有軸", "Z축 공유 축") },
        apiName = "OpalusPageTransitions.Material3.SharedAxisZ",
        specHint = "460ms smooth · 1.08x out / 0.90x in",
        transition = OpalusPageTransitions.Material3.SharedAxisZ.withPlaygroundInterruption(),
    ),
    MaterialFadeThrough(
        category = TransitionCategory.Material3,
        iconId = 10,
        accentHex = 0xff249c48,
        title = { invoke("穿透淡化", "Fade Through", "フェードスルー", "페이드 스루") },
        apiName = "OpalusPageTransitions.Material3.FadeThrough",
        specHint = "460ms smooth · 0.96x out / 0.92x in",
        transition = OpalusPageTransitions.Material3.FadeThrough.withPlaygroundInterruption(),
    ),
    MaterialFade(
        category = TransitionCategory.Material3,
        iconId = 9,
        accentHex = 0xff8e8e93,
        title = { invoke("淡化", "Fade", "マテリアルフェード", "머티리얼 페이드") },
        apiName = "OpalusPageTransitions.Material3.Fade",
        specHint = "200ms in / 80ms out · 0.80→1.0x content",
        transition = OpalusPageTransitions.Material3.Fade.withPlaygroundInterruption(),
    );

    companion object {
        fun random(exclude: TransitionShowcaseItem? = null): TransitionShowcaseItem {
            val pool = if (exclude != null && entries.size > 1) {
                entries.filter { it != exclude }
            } else {
                entries
            }
            return pool.random()
        }
    }
}

internal enum class Nav3TransitionPreset(val label: String) {
    Push("Push"),
    Depth("Depth"),
    Cover("Cover"),
    Bottom("Bottom"),
    Zoom("Zoom"),
    Fade("Fade");

    fun toTransition(): OpalusPageTransition = when (this) {
        Push -> OpalusPageTransitions.Ios.Push
        Depth -> OpalusPageTransitions.HorizontalDepthPush
        Cover -> OpalusPageTransitions.Ios.FullScreenCover
        Bottom -> OpalusPageTransitions.VerticalDepthPush
        Zoom -> OpalusPageTransitions.Ios.Zoom
        Fade -> OpalusPageTransitions.Crossfade
    }.withPlaygroundInterruption()
}

internal fun nav3TransitionForPreset(index: Int): OpalusPageTransition =
    Nav3TransitionPreset.entries[index.coerceIn(0, Nav3TransitionPreset.entries.lastIndex)].toTransition()

@Composable
internal fun Nav3HubScreen(
    onOpenHandoff: () -> Unit = {},
    language: Language,
    motionScale: Float,
    onMotionScaleChange: (Float) -> Unit,
    hideSourceWhileOpen: Boolean = true,
    onHideSourceWhileOpenChange: (Boolean) -> Unit = {},
    thresholdIndex: Int,
    onThresholdIndexChange: (Int) -> Unit,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onOpenEffect: (TransitionShowcaseItem, String) -> Unit,
    onOpenRandom: (String) -> Unit,
    onOpenIosZoom: () -> Unit,
    onOpenIosBackdrop: () -> Unit = {},
) {
    val l = language
    val colors = MaterialTheme.colorScheme
    val backLabel = l("返回", "Back", "戻る", "뒤로")

    Column(
        Modifier.fillMaxSize().background(colors.background),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.widthIn(max = 920.dp).fillMaxWidth().height(76.dp).padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (showBackButton) {
                LiquidIconButton(
                    onBack,
                    Modifier.align(Alignment.CenterStart).excludeSwipeBack()
                        .semantics { contentDescription = backLabel },
                ) { Chevron(reverse = true) }
                Text(
                    l("页面切换", "Page Transitions", "ページ切り替え", "페이지 전환"),
                    Modifier.padding(horizontal = 52.dp),
                    color = colors.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                )
            } else {
                Text(
                    l("页面切换", "Page Transitions", "ページ切り替え", "페이지 전환"),
                    Modifier.align(Alignment.BottomStart).padding(start = 6.dp, bottom = 4.dp),
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp,
                )
            }
        }

        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
            val twoColumn = maxWidth >= 680.dp
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(Modifier.widthIn(max = 920.dp).fillMaxWidth()) {
                    Caption(l("交互实验", "Interaction lab", "操作デモ", "인터랙션 실험"))
                    LiquidList(rows = listOf(LiquidListRow(
                        title = l("多任务与惯性", "Multitasking & momentum", "マルチタスクと慣性", "멀티태스킹과 관성"),
                        subtitle = l("上滑收起，轻点卡片展开", "Swipe up to minimize, tap to expand", "上にスワイプして縮小、タップして展開", "위로 밀어 축소하고 눌러서 펼치기"),
                        showChevron = true, onClick = onOpenHandoff
                    )))
                    Spacer(Modifier.height(10.dp))
                    // Controls bar: Solid Motion scale (1x..20x stepped LiquidSlider) + Hide source card + Threshold selector
                    MotionScaleSliderCard(
                        l = l,
                        motionScale = motionScale,
                        onMotionScaleChange = onMotionScaleChange,
                        tint = colors.primary,
                    )
                    Spacer(Modifier.height(10.dp))
                    LiquidList(
                        modifier = Modifier.excludeSwipeBack(),
                        rows = listOf(
                            LiquidListRow(
                                title = l("拉出时隐藏源卡片", "Hide Source While Open", "展開中は元カードを非表示", "열림 시 원본 카드 숨김"),
                                subtitle = l("保留占位空位，落回后瞬间显形（可关闭保留原卡片可见）", "Keep placeholder slot until landing (disable to keep visible)", "レイアウト位置を保持し着地時に再表示", "자리 유지 후 복귀 시 즉시 표시"),
                                trailing = { LiquidToggle(hideSourceWhileOpen, onHideSourceWhileOpenChange) },
                                onClick = { onHideSourceWhileOpenChange(!hideSourceWhileOpen) },
                            ),
                        ),
                    )
                    Spacer(Modifier.height(10.dp))
                    LiquidSegmentedControl(
                        items = listOf("20%", "35%", "50%"),
                        selectedIndex = thresholdIndex,
                        onSelectedIndexChange = onThresholdIndexChange,
                        modifier = Modifier.fillMaxWidth().excludeSwipeBack(),
                    )
                    Text(
                        l("滑动关闭触发阈值（未超过则反向动画回弹）", "Swipe dismiss threshold (rebounds smoothly below)", "スワイプ閾値（未満でリバウンド）", "스와이프 임계값 (미만 시 되돌아감)"),
                        Modifier.padding(start = 16.dp, top = 6.dp, bottom = 6.dp),
                        color = colors.onSurfaceVariant,
                        fontSize = 12.sp,
                    )

                    Spacer(Modifier.height(12.dp))
                    // Featured Infinite Random Stack card (LiquidGlassSurface)
                    val randomSourceId = "hub_random_stack"
                    LiquidGlassSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .opalusMatchedTransitionSource(randomSourceId, cornerRadius = 22.dp, containerColor = Color(0xff1d4ed8))
                            .excludeSwipeBack(),
                        shape = RoundedCornerShape(22.dp),
                        style = LiquidGlassDefaults.prominent(
                            isDark = LiquidTheme.isDark,
                            accentColor = Color(0xff2563eb),
                            interactive = true,
                        ),
                        isolateBackdrop = true,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .clickable { onOpenRandom(randomSourceId) }
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    l("随机效果 · 无限叠加", "Random · Infinite Stack", "ランダム・無限重ね", "랜덤 · 무한 스택"),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    l("每一层随机抽取一种转场效果，支持无限层继续打开", "Every pushed layer picks a random transition with unlimited depth", "階層ごとにランダムなトランジションを適用", "각 계층마다 랜덤 전환 효과를 무한 중첩"),
                                    color = Color.White.copy(alpha = 0.86f),
                                    fontSize = 13.sp,
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Text("✦", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    val iosExamples = listOf(
                        LiquidListRow(
                            title = l("缩放转场 · 场景 1–3", "Zoom · Scenes 1–3", "ズーム・シーン 1–3", "확대 전환 · 장면 1–3"),
                            subtitle = "Zoom Transition · Matched Source",
                            leading = { SettingsIcon(7) }, showChevron = true, onClick = onOpenIosZoom,
                        ),
                        LiquidListRow(
                            title = l("天气仪表盘 · 场景 4", "Weather · Scene 4", "天気・シーン 4", "날씨 · 장면 4"),
                            subtitle = "Zoom Transition · Background Dimming",
                            leading = { SettingsIcon(7) }, showChevron = true, onClick = onOpenIosBackdrop,
                        ),
                    )
                    val leftColumn: @Composable () -> Unit = {
                        TransitionCategorySection(TransitionCategory.DesktopAndExpressive, l, onOpenEffect)
                        TransitionCategorySection(TransitionCategory.Ios, l, onOpenEffect, iosExamples)
                    }
                    val rightColumn: @Composable () -> Unit = {
                        TransitionCardExpandSection(l, onOpenEffect)
                        TransitionCategorySection(TransitionCategory.Material3, l, onOpenEffect)
                    }

                    if (twoColumn) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                        ) {
                            Column(Modifier.weight(1f)) { leftColumn() }
                            Column(Modifier.weight(1f)) { rightColumn() }
                        }
                    } else {
                        TransitionCardExpandSection(l, onOpenEffect)
                        TransitionCategorySection(TransitionCategory.Ios, l, onOpenEffect, iosExamples)
                        TransitionCategorySection(TransitionCategory.DesktopAndExpressive, l, onOpenEffect)
                        TransitionCategorySection(TransitionCategory.Material3, l, onOpenEffect)
                    }

                    Spacer(Modifier.height(44.dp))
                }
            }
        }
    }
}

@Composable
private fun TransitionCategorySection(
    category: TransitionCategory,
    l: Language,
    onOpenEffect: (TransitionShowcaseItem, String) -> Unit,
    extraRows: List<LiquidListRow> = emptyList(),
) {
    val items = TransitionShowcaseItem.entries.filter { it.category == category }
    Caption(category.label(l))
    LiquidList(
        modifier = Modifier.excludeSwipeBack(),
        rows = items.map { item ->
            LiquidListRow(
                title = item.title(l),
                subtitle = item.specHint,
                leading = { SettingsIcon(item.iconId) },
                showChevron = true,
                onClick = { onOpenEffect(item, "hub_${item.name}") },
            )
        } + extraRows,
    )
}

@Composable
private fun CardExpandLiquidRow(
    item: TransitionShowcaseItem,
    l: Language,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val row = when (item) {
        TransitionShowcaseItem.CardLift -> LiquidListRow(
            title = l("日程卡片 · 卡片展开", "Schedule Card · Card Expansion", "予定カード・リフト", "일정 카드 · 리프트"),
            subtitle = l("16:00 设计评审 · Present ζ=0.86 / Page ζ=1.0", "16:00 Design Review · Present ζ=0.86", "16:00 デザインレビュー", "16:00 디자인 리뷰"),
            leading = {
                Column(
                    Modifier
                        .size(width = 40.dp, height = 42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFFF9500).copy(alpha = 0.14f)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text("WED", color = Color(0xFFFF9500), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    Text("31", color = colors.onSurface, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            },
            showChevron = true,
            onClick = onClick,
        )
        TransitionShowcaseItem.CardZoom -> LiquidListRow(
            title = l("精选相册 · iOS 缩放", "Featured Photo · iOS Zoom", "注目写真・ズーム", "추천 사진 · 줌"),
            subtitle = l("极光山谷 · 支持下拉/右滑/双指捏合返回", "Aurora Ridge · Pan / Swipe / Pinch dismiss", "オーロラ渓谷・スワイプ/ピンチ対応", "오로라 협곡 · 팬/스와이프/핀치"),
            leading = {
                Box(
                    Modifier
                        .size(width = 46.dp, height = 42.dp)
                        .clip(RoundedCornerShape(10.dp)),
                ) {
                    SceneIllustrationCanvas(showcasePosters[0], Modifier.fillMaxSize())
                }
            },
            showChevron = true,
            onClick = onClick,
        )
        else -> LiquidListRow(
            title = l("快捷笔记 · 容器变换", "Quick Note · Container Transform", "クイックメモ・コンテナ変換", "빠른 메모 · 컨테이너 변환"),
            subtitle = l("新建图文草稿 · 480ms 临界阻尼平稳展开", "New draft · 480ms critically damped morph", "新規下書き・480ms臨界減衰", "새 초안 · 480ms 임계 감쇠"),
            leading = {
                Box(
                    Modifier
                        .size(width = 40.dp, height = 42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF34C759).copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("✎", color = Color(0xFF249C48), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            },
            showChevron = true,
            onClick = onClick,
        )
    }
    LiquidList(
        rows = listOf(row),
        modifier = modifier,
    )
}

@Composable
private fun TransitionCardExpandSection(
    l: Language,
    onOpenEffect: (TransitionShowcaseItem, String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val items = TransitionShowcaseItem.entries.filter { it.category == TransitionCategory.CardExpand }
    Caption(TransitionCategory.CardExpand.label(l))
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.forEach { item ->
            val sourceId = "hub_${item.name}"
            CardExpandLiquidRow(
                item = item,
                l = l,
                onClick = { onOpenEffect(item, sourceId) },
                modifier = Modifier
                    .fillMaxWidth()
                    .opalusMatchedTransitionSource(
                        id = sourceId,
                        cornerRadius = 22.dp,
                        containerColor = colors.surface,
                        flightContent = { CardExpandLiquidRow(item, l, onClick = null, modifier = Modifier.fillMaxSize()) },
                    )
                    .excludeSwipeBack(),
            )
        }
    }
}

private val layerPalette = listOf(
    Color(0xff007aff),
    Color(0xff5856d6),
    Color(0xffaf52de),
    Color(0xffff2d55),
    Color(0xffff9500),
    Color(0xff34c759),
    Color(0xff008b93),
)

@Composable
internal fun TransitionDemoScreen(
    routeId: Int,
    item: TransitionShowcaseItem,
    depth: Int,
    isRandomMode: Boolean,
    language: Language,
    motionScale: Float,
    onMotionScaleChange: (Float) -> Unit,
    onStackSameOrRandom: (String) -> Unit,
    onStackRandom: (String) -> Unit,
    onBack: () -> Unit,
) {
    val l = language
    val colors = MaterialTheme.colorScheme
    val backGesture = LocalOpalusBackGesture.current
    var count by rememberSaveable { mutableIntStateOf(0) }
    var note by rememberSaveable { mutableStateOf("") }
    val backLabel = l("返回", "Back", "戻る", "뒤로")
    val tint = layerPalette[(depth - 1).coerceAtLeast(0) % layerPalette.size]
    val sameSourceId = "layer_${routeId}_same"
    val randSourceId = "layer_${routeId}_rand"
    val progressPct = (backGesture.progress * 100f).toInt()

    TransitionSurfaces(l) { surfacePanel ->
        Column(
            Modifier.fillMaxSize().background(colors.background),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier.widthIn(max = 680.dp).fillMaxWidth().height(76.dp).padding(horizontal = 18.dp),
                contentAlignment = Alignment.Center,
            ) {
                LiquidIconButton(
                    onBack,
                    Modifier.align(Alignment.CenterStart).excludeSwipeBack()
                        .semantics { contentDescription = backLabel },
                ) { Chevron(reverse = true) }
                Text(
                    "${item.title(l)} · #$depth",
                    Modifier.padding(horizontal = 52.dp),
                    color = colors.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                )
            }

            Column(
                Modifier.widthIn(max = 680.dp).fillMaxWidth().weight(1f)
                    .verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
            ) {
                // Layer badge & spec header (LiquidGroupBox + LiquidBadge + LiquidProgressView)
                LiquidGroupBox(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                LiquidBadge(
                                    text = if (isRandomMode) l("随机层 #$depth", "Random #$depth", "ランダム #$depth", "랜덤 #$depth")
                                    else l("第 $depth 层", "Layer $depth", "階層 $depth", "레이어 $depth"),
                                    tint = tint,
                                )
                                Text(item.category.label(l), color = colors.onSurfaceVariant, fontSize = 13.sp)
                            }
                            SwipeDirectionHintPill(l = l, transition = item.transition, tint = tint)
                        }
                        Text(item.apiName, color = colors.onSurface, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text(item.specHint, color = colors.onSurfaceVariant, fontSize = 13.sp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                l("当前返回进度 $progressPct%", "Interactive dismiss $progressPct%", "戻り進捗 $progressPct%", "뒤로 진행 $progressPct%"),
                                color = if (backGesture.isActive) tint else colors.onSurfaceVariant.copy(alpha = 0.72f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            )
                            LiquidProgressView(
                                progress = backGesture.progress,
                                tint = tint,
                                trackHeight = 5.dp,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                surfacePanel()
                Spacer(Modifier.height(14.dp))

                // Primary matched-source stacking card (LiquidList)
                val stackCardBody: @Composable (Modifier, (() -> Unit)?) -> Unit = { m, click ->
                    LiquidList(
                        modifier = m,
                        rows = listOf(
                            LiquidListRow(
                                title = if (isRandomMode) {
                                    l("随机效果继续叠加第 ${depth + 1} 层", "Push random layer #${depth + 1}", "ランダムで階層 #${depth + 1} を開く", "랜덤으로 레이어 #${depth + 1} 추가")
                                } else {
                                    l("同效果继续叠加第 ${depth + 1} 层", "Stack ${item.title(l)} #${depth + 1}", "同じ効果で階層 #${depth + 1} を重ねる", "같은 효과로 레이어 #${depth + 1} 중첩")
                                },
                                subtitle = l("支持无限多层同时叠加与逐层跟手返回", "Unlimited layers with independent state and interactive pop", "無限に重ねて状態保持＆戻りジェスチャー", "무한 중첩 및 개별 상태 유지"),
                                leading = {
                                    Box(
                                        Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(tint),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text("+", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                                    }
                                },
                                showChevron = true,
                                onClick = click,
                            )
                        ),
                    )
                }
                stackCardBody(
                    Modifier
                        .fillMaxWidth()
                        .opalusMatchedTransitionSource(
                            id = sameSourceId,
                            cornerRadius = 22.dp,
                            containerColor = colors.surface,
                            flightContent = { stackCardBody(Modifier.fillMaxSize(), null) },
                        ),
                ) { onStackSameOrRandom(sameSourceId) }

                Spacer(Modifier.height(10.dp))

                // Secondary card: mix in a random transition from this layer (LiquidList)
                if (!isRandomMode) {
                    val randCardBody: @Composable (Modifier, (() -> Unit)?) -> Unit = { m, click ->
                        LiquidList(
                            modifier = m,
                            rows = listOf(
                                LiquidListRow(
                                    title = l("随机效果再叠一层", "Stack a random transition", "ランダム効果でさらに重ねる", "랜덤 효과로 한 층 더 열기"),
                                    leading = {
                                        Box(
                                            Modifier.size(32.dp).clip(RoundedCornerShape(9.dp))
                                                .background(Brush.linearGradient(listOf(Color(0xff007aff), Color(0xffaf52de)))),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text("✦", color = Color.White, fontSize = 15.sp)
                                        }
                                    },
                                    showChevron = true,
                                    onClick = click,
                                )
                            ),
                        )
                    }
                    randCardBody(
                        Modifier
                            .fillMaxWidth()
                            .opalusMatchedTransitionSource(
                                id = randSourceId,
                                cornerRadius = 22.dp,
                                containerColor = colors.surface,
                                flightContent = { randCardBody(Modifier.fillMaxSize(), null) },
                            ),
                    ) { onStackRandom(randSourceId) }
                    Spacer(Modifier.height(10.dp))
                }

                Caption(l("本层控制与独立状态", "Layer controls & state", "階層設定と状態", "레이어 제어 및 상태"))
                MotionScaleSliderCard(
                    l = l,
                    motionScale = motionScale,
                    onMotionScaleChange = onMotionScaleChange,
                    tint = tint,
                )
                Spacer(Modifier.height(10.dp))
                LiquidList(
                    rows = listOf(
                        LiquidListRow(
                            l("轻点计数（本层独立）", "Layer counter", "階層カウント", "레이어 카운터"),
                            valueText = count.toString(),
                            onClick = { count++ },
                        ),
                    ),
                )
                Spacer(Modifier.height(12.dp))
                LiquidTextField(
                    note,
                    { note = it },
                    Modifier.fillMaxWidth().excludeSwipeBack(),
                    placeholder = l("记录本层备注（第 $depth 层）", "Note for layer #$depth", "階層 #$depth のメモ", "레이어 #$depth 메모"),
                )
                Spacer(Modifier.height(16.dp))
                LiquidButton(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth().excludeSwipeBack(),
                    style = LiquidButtonStyle.Secondary,
                ) {
                    Text(l("返回上一层", "Pop layer #$depth", "前の階層へ戻る", "이전 레이어로 돌아가기"))
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    when {
                        item.transition.effect == OpalusPageTransition.Effect.IosZoom -> l(
                            "提示：在空白处向下拖拽（橡胶阻尼+缩放）或向右轻拂，松手带惯性落回源卡片。",
                            "Tip: Drag down with rubber-banding or swipe right anywhere outside buttons to fly back to source.",
                            "ヒント：空白を下にドラッグまたは右スワイプして元のカードへ戻れます。",
                            "팁: 빈 공간을 아래로 드래그하거나 오른쪽으로 밀어 원본 카드로 복귀하세요."
                        )
                        item.transition.direction == SwipeDirection.Down -> l(
                            "提示：在任意空白区域向下拖动即可 1:1 跟手关闭，未超过阈值将反向动画回弹。",
                            "Tip: Drag downward outside buttons to dismiss interactively; below threshold rebounds smoothly.",
                            "ヒント：ボタン以外を下にドラッグして閉じます。閾値未満なら滑らかに戻ります。",
                            "팁: 버튼 외 영역을 아래로 드래그해 닫기. 임계값 미만은 부드럽게 되돌아갑니다."
                        )
                        (item.transition.effect == OpalusPageTransition.Effect.IosPush && item.transition.backGestureRegion == BackGestureRegion.LeadingEdge) -> l(
                            "从当前页面左缘 20dp 内向右拖动。进场、退出或回弹时，也能抓住移动中的页边。",
                            "Drag right within 20dp of the page’s left edge, even while it opens, closes or rebounds.",
                            "ページの左端20dp以内から右へドラッグ。移動中の端もつかめます。",
                            "페이지 왼쪽 가장자리 20dp 안에서 오른쪽으로 미세요. 이동 중에도 잡을 수 있어요."
                        )
                        else -> l(
                            "提示：在任意空白区域向右拖动即可 1:1 跟手返回，未超过阈值将反向动画回弹。",
                            "Tip: Swipe right outside buttons to pop interactively; below threshold rebounds smoothly.",
                            "ヒント：ボタン以外を右にスワイプして戻ります。閾値未満なら滑らかに戻ります。",
                            "팁: 버튼 외 영역을 오른쪽으로 밀어 돌아가기. 임계값 미만은 부드럽게 되돌아갑니다."
                        )
                    },
                    Modifier.padding(horizontal = 8.dp),
                    color = colors.onSurfaceVariant,
                    fontSize = 13.sp,
                )
                Spacer(Modifier.height(44.dp))
            }
        }
    }
}

// ── Preserved legacy helpers used by existing unit tests ─────────────────────

@Composable
internal fun Nav3Layers(stack: MutableList<Int>, l: Language, onExit: () -> Unit = {}) {
    var presetIndex by rememberSaveable { mutableIntStateOf(0) }
    val motion = remember(presetIndex) { nav3TransitionForPreset(presetIndex) }

    OpalusNavDisplay(
        backStack = stack,
        onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
        modifier = Modifier.fillMaxSize().opalusSwipeBack(),
        transition = motion,
        entryProvider = { level ->
            NavEntry(level) {
                Nav3LevelScreen(
                    level = level,
                    language = l,
                    presetIndex = presetIndex,
                    onPresetIndexChange = { presetIndex = it },
                    motion = motion,
                    canSwipeBackHere = level > 1,
                    onPushNext = {
                        if (stack.lastOrNull() == level && level < 3) {
                            stack.add(level + 1)
                        }
                    },
                    onBack = {
                        if (stack.lastOrNull() == level) {
                            if (stack.size > 1) stack.removeAt(stack.lastIndex) else onExit()
                        }
                    },
                )
            }
        },
    )
}

@Composable
internal fun Nav3LevelScreen(
    level: Int,
    language: Language,
    presetIndex: Int,
    onPresetIndexChange: (Int) -> Unit,
    motion: OpalusPageTransition,
    canSwipeBackHere: Boolean,
    showBackButton: Boolean = true,
    onPushNext: () -> Unit,
    onOpenVertical: (() -> Unit)? = null,
    onBack: () -> Unit,
) {
    val l = language
    var count by rememberSaveable { mutableIntStateOf(0) }
    var text by rememberSaveable { mutableStateOf("") }
    var slider by rememberSaveable { mutableFloatStateOf(.5f) }
    val colors = MaterialTheme.colorScheme
    val back = l("返回", "Back", "戻る", "뒤로")
    val listTitle = l("页面列表", "Pages", "ページ一覧", "페이지 목록")
    val detail = l("页面详情", "Page details", "ページ詳細", "페이지 상세")
    val title = when (level) {
        1 -> "Navigation 3"
        2 -> listTitle
        else -> detail
    }
    val isVertical = motion.direction == SwipeDirection.Down || motion.direction == SwipeDirection.Up

    Column(
        Modifier.fillMaxSize().background(colors.background).safeDrawingPadding().imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.widthIn(max = 680.dp).fillMaxWidth().height(76.dp).padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            if (showBackButton) {
                LiquidIconButton(
                    onBack,
                    Modifier.align(Alignment.CenterStart).excludeSwipeBack()
                        .semantics { contentDescription = back }
                ) { Chevron(reverse = true) }
                Text(
                    title,
                    Modifier.padding(horizontal = 52.dp),
                    color = colors.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp
                )
            } else {
                Text(
                    title,
                    Modifier.align(Alignment.BottomStart).padding(start = 6.dp, bottom = 4.dp),
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp
                )
            }
        }
        Column(
            Modifier.widthIn(max = 680.dp).fillMaxWidth().weight(1f)
                .verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
        ) {
            val dragged = remember { mutableStateOf(false) }
            LiquidList(
                modifier = Modifier.excludeSwipeBack().pointerInput(level) {
                    awaitEachGesture {
                        val down = awaitFirstDown(false, PointerEventPass.Initial)
                        dragged.value = false
                        do {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change == null || (change.position - down.position).getDistance() > viewConfiguration.touchSlop) {
                                dragged.value = true
                            }
                        } while (event.changes.any { it.pressed })
                    }
                },
                rows = buildList {
                    add(
                        LiquidListRow(
                            title = when (level) {
                                1 -> listTitle
                                2 -> detail
                                else -> l("返回上一级", "Back to pages", "一覧に戻る", "목록으로 돌아가기")
                            },
                            leading = { SettingsIcon(if (level == 1) 3 else 0) },
                            showChevron = level < 3,
                            onClick = {
                                if (!dragged.value) {
                                    if (level == 3) onBack() else onPushNext()
                                }
                            }
                        )
                    )
                    if (onOpenVertical != null) {
                        add(
                            LiquidListRow(
                                title = l("上下滑动演示", "Vertical swipe demo", "垂直スワイプデモ", "수직 스와이프 데모"),
                                subtitle = "Cover / BottomPush",
                                leading = { SettingsIcon(1) },
                                showChevron = true,
                                onClick = {
                                    if (!dragged.value) {
                                        onOpenVertical()
                                    }
                                }
                            )
                        )
                    }
                }
            )
            Text(
                when {
                    !canSwipeBackHere -> l("轻点列表项，逐层打开页面。", "Tap the row to explore the next page.", "行をタップして次のページを開きます。", "항목을 눌러 다음 페이지를 여세요.")
                    isVertical -> l("在任意非按钮区域向下滑动或拖动鼠标，可跟手返回上一页。", "Swipe or drag down outside buttons to return interactively.", "ボタン以外の領域を下にスワイプ・ドラッグして戻ります。", "버튼 외 영역을 아래로 밀거나 드래그해 돌아가세요.")
                    else -> l("在任意非按钮区域向右滑动或拖动鼠标，可跟手返回上一页。", "Swipe or drag right outside buttons to return interactively.", "ボタン以外の領域を右にスワイプ・ドラッグして戻ります。", "버튼 외 영역을 오른쪽으로 밀거나 드래그해 돌아가세요.")
                },
                Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                color = colors.onSurfaceVariant,
                fontSize = 14.sp
            )
            Caption(l("转场动效", "Transition", "トランジション", "전환 효과"))
            LiquidSegmentedControl(
                items = Nav3TransitionPreset.entries.map { it.label },
                selectedIndex = presetIndex,
                onSelectedIndexChange = onPresetIndexChange,
                modifier = Modifier.fillMaxWidth().excludeSwipeBack()
            )
            Caption(l("本页状态", "Page state", "ページの状態", "페이지 상태") + " · $level / 3")
            LiquidList(
                modifier = Modifier.excludeSwipeBack(),
                rows = listOf(
                    LiquidListRow(
                        l("轻点计数", "Tap to count", "タップで加算", "눌러서 더하기"),
                        valueText = count.toString(),
                        onClick = { count++ }
                    )
                )
            )
            Spacer(Modifier.height(16.dp))
            LiquidTextField(
                text,
                { text = it },
                Modifier.fillMaxWidth().excludeSwipeBack(),
                placeholder = l("添加备注", "Add a note", "メモを追加", "메모 추가")
            )
            Spacer(Modifier.height(16.dp))
            LiquidSlider(slider, { slider = it }, modifier = Modifier.excludeSwipeBack())
            Caption(l("滚动位置", "Scroll position", "スクロール位置", "스크롤 위치"))
            LiquidList(rows = List(20) { i -> LiquidListRow(title, valueText = "${i + 1} / 20") })
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
internal fun Nav3VerticalScreen(
    language: Language,
    modeIndex: Int,
    onModeIndexChange: (Int) -> Unit,
    thresholdIndex: Int = 1,
    onThresholdIndexChange: (Int) -> Unit = {},
    threshold: Float = 0.35f,
    onOpenNested: () -> Unit,
    onBack: () -> Unit,
) {
    val l = language
    val colors = MaterialTheme.colorScheme
    val back = l("关闭", "Close", "閉じる", "닫기")
    val isBottomPush = modeIndex == 1
    var count by rememberSaveable { mutableIntStateOf(0) }

    Column(
        Modifier.fillMaxSize().background(colors.background).safeDrawingPadding().imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.widthIn(max = 680.dp).fillMaxWidth().height(76.dp).padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            LiquidIconButton(
                onBack,
                Modifier.align(Alignment.CenterStart).excludeSwipeBack()
                    .semantics { contentDescription = back }
            ) { Chevron(reverse = true) }
            Text(
                if (isBottomPush) "Vertical Depth Push" else "Cover (↕)",
                Modifier.padding(horizontal = 52.dp),
                color = colors.onSurface,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp
            )
        }
        Column(
            Modifier.widthIn(max = 680.dp).fillMaxWidth().weight(1f).padding(horizontal = 16.dp)
        ) {
            Caption(l("垂直转场模式", "Vertical style", "垂直トランジション", "수직 전환 스타일"))
            LiquidSegmentedControl(
                items = listOf("Cover", "BottomPush"),
                selectedIndex = modeIndex,
                onSelectedIndexChange = onModeIndexChange,
                modifier = Modifier.fillMaxWidth().excludeSwipeBack()
            )
            Caption(l("关闭触发阈值（未超过则反向回弹）", "Dismiss threshold (rebounds below)", "閉じる閾値（未満でリバウンド）", "닫기 임계값 (미만 시 되돌아감)"))
            LiquidSegmentedControl(
                items = listOf("20%", "35%", "50%"),
                selectedIndex = thresholdIndex,
                onSelectedIndexChange = onThresholdIndexChange,
                modifier = Modifier.fillMaxWidth().excludeSwipeBack()
            )
            Spacer(Modifier.height(16.dp))
            LiquidList(
                modifier = Modifier.excludeSwipeBack(),
                rows = listOf(
                    LiquidListRow(
                        title = l("继续弹出下一页", "Present next vertical page", "次のページを表示", "다음 페이지 열기"),
                        leading = { SettingsIcon(3) },
                        showChevron = true,
                        onClick = onOpenNested
                    ),
                    LiquidListRow(
                        title = l("轻点计数", "Tap to count", "タップで加算", "눌러서 더하기"),
                        valueText = count.toString(),
                        onClick = { count++ }
                    )
                )
            )
            Spacer(Modifier.weight(1f))
            val backGesture = LocalOpalusBackGesture.current
            val progressPct = (backGesture.progress * 100f).toInt()
            val thresholdPct = (threshold * 100f).toInt()
            val willCommit = backGesture.progress >= threshold
            val fgAlphaPct = ((1f - backGesture.progress) * 100f).toInt()
            val homeAlphaPct = (18 + 82 * backGesture.progress).toInt()
            Text(
                if (backGesture.isActive) {
                    val actionHint = if (willCommit) {
                        l("松手关闭", "release to close", "離して閉じる", "놓으면 닫기")
                    } else {
                        l("松手回弹", "release to rebound", "離して戻る", "놓으면 복귀")
                    }
                    l(
                        "进度 $progressPct% / 阈值 $thresholdPct%（$actionHint）· 顶层 $fgAlphaPct% · 首页 $homeAlphaPct%",
                        "Progress $progressPct% / $thresholdPct% ($actionHint) · Top $fgAlphaPct% · Home $homeAlphaPct%",
                        "進捗 $progressPct% / 閾値 $thresholdPct%（$actionHint）· 上層 $fgAlphaPct% · 背景 $homeAlphaPct%",
                        "진행 $progressPct% / 임계값 $thresholdPct% ($actionHint) · 상단 $fgAlphaPct% · 배경 $homeAlphaPct%"
                    )
                } else {
                    l(
                        "↓ 向下拖动：超过 $thresholdPct% 松手平滑关闭，未超过则反向动画回弹",
                        "↓ Drag down: >= $thresholdPct% settles closed, below rebounds smoothly",
                        "↓ 下にドラッグ：$thresholdPct%以上で閉じ、未満で滑らかに戻ります",
                        "↓ 아래로 드래그: $thresholdPct% 이상이면 닫히고 미만이면 되돌아갑니다"
                    )
                },
                Modifier.align(Alignment.CenterHorizontally).padding(bottom = 36.dp),
                color = colors.onSurfaceVariant,
                fontSize = 13.sp
            )
        }
    }
}

/** Solid-surface 1x..20x animation speed slider card shared across all transition demo pages. */
@Composable
internal fun MotionScaleSliderCard(
    l: Language,
    motionScale: Float,
    onMotionScaleChange: (Float) -> Unit,
    tint: Color = MaterialTheme.colorScheme.primary,
    onDarkBackdrop: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val isDark = LiquidTheme.isDark || onDarkBackdrop
    val cardBg = if (onDarkBackdrop) {
        Color(0xFF1A233D)
    } else if (isDark) {
        Color(0xFF1C1C1E)
    } else {
        Color.White
    }
    val borderColor = if (isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.06f)
    val titleColor = if (onDarkBackdrop) Color.White else MaterialTheme.colorScheme.onSurface
    val labelColor = if (onDarkBackdrop) Color.White.copy(alpha = 0.70f) else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(cardBg)
            .border(0.5.dp, borderColor, RoundedCornerShape(22.dp))
            .excludeSwipeBack()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                l("动画时长缩放", "Animation Duration Scale", "アニメーション倍率", "애니메이션 배속"),
                color = titleColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
            )
            LiquidBadge(text = "${motionScale.roundToInt()}x", tint = tint)
        }
        LiquidSlider(
            value = motionScale,
            onValueChange = { onMotionScaleChange(it.roundToInt().coerceIn(1, 20).toFloat()) },
            valueRange = 1f..20f,
            steps = 18,
            tint = tint,
            minimumValueLabel = { Text("1x", fontSize = 11.sp, color = labelColor) },
            maximumValueLabel = { Text("20x", fontSize = 11.sp, color = labelColor) },
            modifier = Modifier.fillMaxWidth().excludeSwipeBack(),
        )
    }
}

/** Compact directional swipe-back hint pill rendered near the top of each transition demo page. */
@Composable
internal fun SwipeDirectionHintPill(
    l: Language,
    transition: OpalusPageTransition,
    tint: Color = MaterialTheme.colorScheme.primary,
    onDarkBackdrop: Boolean = false,
    customLabel: String? = null,
    modifier: Modifier = Modifier,
) {
    val label = customLabel ?: when {
        transition.effect == OpalusPageTransition.Effect.IosZoom && transition.direction == SwipeDirection.Up ->
            l("↑ 上滑 / → 右滑返回", "↑ Swipe Up / → Right", "↑ 上スワイプ / → 右戻り", "↑ 위로 / → 오른쪽 스와이프")
        transition.effect == OpalusPageTransition.Effect.IosZoom ->
            l("↓ 下拉 / → 右滑返回", "↓ Pull Down / → Right", "↓ 下スワイプ / → 右戻り", "↓ 아래로 / → 오른쪽 스와이프")
        transition.backGestureRegion == BackGestureRegion.LeadingEdge ->
            l("→ 仅左边缘右滑返回", "→ Edge Swipe Right", "→ 左端から右スワイプ", "→ 왼쪽 가장자리 스와이프")
        transition.effect == OpalusPageTransition.Effect.BottomPush ->
            l("↓ 下拉 / → 右滑返回", "↓ Pull Down / → Right", "↓ 下スワイプ / → 右戻り", "↓ 아래로 / → 오른쪽 스와이프")
        transition.direction == SwipeDirection.Up ->
            l("↑ 上滑返回", "↑ Swipe Up", "↑ 上スワイプで戻る", "↑ 위로 스와이프")
        transition.direction == SwipeDirection.Down ->
            l("↓ 下拉返回", "↓ Pull Down", "↓ 下スワイプで戻る", "↓ 아래로 끌기")
        transition.direction == SwipeDirection.Start || transition.direction == SwipeDirection.Left ->
            l("← 左滑返回", "← Swipe Left", "← 左スワイプで戻る", "← 왼쪽 스와이프")
        else ->
            l("→ 右滑返回", "→ Swipe Right", "→ 右スワイプで戻る", "→ 오른쪽 스와이프")
    }
    val bg = if (onDarkBackdrop) Color.White.copy(alpha = 0.14f) else tint.copy(alpha = if (LiquidTheme.isDark) 0.22f else 0.12f)
    val fg = if (onDarkBackdrop) Color.White.copy(alpha = 0.92f) else if (LiquidTheme.isDark) Color.White.copy(alpha = 0.90f) else tint
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = fg, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}
