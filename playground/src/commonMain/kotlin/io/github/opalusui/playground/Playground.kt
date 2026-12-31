package io.github.opalusui.playground

import androidx.compose.animation.*
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlin.math.abs
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavEntry
import io.github.opalusui.opalus.ui.adapter.nav3.OpalusNav3Metadata
import io.github.opalusui.opalus.ui.adapter.nav3.OpalusNavDisplay
import io.github.opalusui.opalus.ui.adapter.nav3.opalusSwipeBack
import io.github.opalusui.opalus.ui.animation.OpalusPageTransitions
import io.github.opalusui.opalus.ui.liquid.foundation.*
import io.github.opalusui.opalus.ui.liquid.controls.*
import io.github.opalusui.opalus.ui.surface.SurfaceHost
import io.github.opalusui.playground.resources.Res
import io.github.opalusui.playground.resources.noto_sans_sc_vf
import org.jetbrains.compose.resources.Font

internal class SwipeBackBlocker {
    var blocked: Boolean = false
}

internal val LocalSwipeBackBlocker = staticCompositionLocalOf<SwipeBackBlocker?> { null }

internal fun Modifier.blockPredictiveBack(): Modifier = composed {
    val blocker = LocalSwipeBackBlocker.current ?: return@composed this
    this.pointerInput(blocker) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                if (event.changes.any { it.changedToDownIgnoreConsumed() }) {
                    blocker.blocked = true
                }
            }
        }
    }
}

private enum class Accent(val light: Color, val dark: Color, val title: Language.() -> String) {
    Blue(Color(0xff007aff), Color(0xff409cff), { invoke("蓝色", "Blue", "ブルー", "파랑") }),
    Purple(Color(0xffaf52de), Color(0xffbf5af2), { invoke("紫色", "Purple", "パープル", "보라") }),
    Pink(Color(0xffff2d55), Color(0xffff375f), { invoke("粉色", "Pink", "ピンク", "분홍") }),
    Red(Color(0xffff3b30), Color(0xffff453a), { invoke("红色", "Red", "レッド", "빨강") }),
    Orange(Color(0xffe87900), Color(0xffff9f0a), { invoke("橙色", "Orange", "オレンジ", "주황") }),
    Green(Color(0xff249c48), Color(0xff30d158), { invoke("绿色", "Green", "グリーン", "초록") }),
    Teal(Color(0xff008b93), Color(0xff40c8e0), { invoke("青色", "Teal", "ティール", "청록") });

    fun color(darkMode: Boolean) = if (darkMode) dark else light
}

private data class Page(val section: Section?, val sample: Sample?) {
    val depth get() = when {
        sample != null -> 2
        section != null -> 1
        else -> 0
    }
}

private fun AnimatedContentTransitionScope<Page>.navigationTransition(): ContentTransform {
    val easing = CubicBezierEasing(.22f, .8f, .2f, 1f)
    return when {
        targetState.depth > initialState.depth ->
            slideInHorizontally(tween(350, easing = easing)) { it } togetherWith
                slideOutHorizontally(tween(350, easing = easing)) { -it / 4 }
        targetState.depth < initialState.depth ->
            (slideInHorizontally(tween(350, easing = easing)) { -it / 4 } togetherWith
                slideOutHorizontally(tween(350, easing = easing)) { it }).apply { targetContentZIndex = -1f }
        else -> fadeIn(tween(150)) togetherWith fadeOut(tween(150))
    }
}

@Composable
private fun rememberPlaygroundFontFamily(): FontFamily {
    val regular = Font(Res.font.noto_sans_sc_vf, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400)))
    val medium = Font(Res.font.noto_sans_sc_vf, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500)))
    val semiBold = Font(Res.font.noto_sans_sc_vf, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600)))
    val bold = Font(Res.font.noto_sans_sc_vf, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700)))
    return remember(regular, medium, semiBold, bold) {
        FontFamily(regular, medium, semiBold, bold)
    }
}

private fun playgroundTypography(fontFamily: FontFamily): Typography {
    val base = Typography()
    return Typography(
        displayLarge = base.displayLarge.copy(fontFamily = fontFamily),
        displayMedium = base.displayMedium.copy(fontFamily = fontFamily),
        displaySmall = base.displaySmall.copy(fontFamily = fontFamily),
        headlineLarge = base.headlineLarge.copy(fontFamily = fontFamily),
        headlineMedium = base.headlineMedium.copy(fontFamily = fontFamily),
        headlineSmall = base.headlineSmall.copy(fontFamily = fontFamily),
        titleLarge = base.titleLarge.copy(fontFamily = fontFamily),
        titleMedium = base.titleMedium.copy(fontFamily = fontFamily),
        titleSmall = base.titleSmall.copy(fontFamily = fontFamily),
        bodyLarge = base.bodyLarge.copy(fontFamily = fontFamily),
        bodyMedium = base.bodyMedium.copy(fontFamily = fontFamily),
        bodySmall = base.bodySmall.copy(fontFamily = fontFamily),
        labelLarge = base.labelLarge.copy(fontFamily = fontFamily),
        labelMedium = base.labelMedium.copy(fontFamily = fontFamily),
        labelSmall = base.labelSmall.copy(fontFamily = fontFamily)
    )
}

@Composable
internal fun Playground(
    initial: Sample? = null,
    initialLanguage: Language = Language.ZH,
    initialDark: Boolean = isSystemInDarkTheme(),
    predictiveBackHandler: @Composable (
        enabled: Boolean,
        onProgress: (Float) -> Unit,
        onCancel: () -> Unit,
        onCommit: () -> Unit
    ) -> Unit = { _, _, _, _ -> },
    backHandler: @Composable (Boolean, () -> Unit) -> Unit = { _, _ -> }
) {
    var l by rememberSaveable { mutableStateOf(initialLanguage) }
    var dark by rememberSaveable { mutableStateOf(initialDark) }
    var quality by rememberSaveable { mutableStateOf(LiquidRenderQuality.Liquid) }
    var hapticsPreset by rememberSaveable { mutableStateOf(LiquidHapticsPreset.AppleNative) }
    var section by rememberSaveable { mutableStateOf(initial?.section) }
    var sample by rememberSaveable { mutableStateOf(initial) }
    var query by rememberSaveable { mutableStateOf("") }
    var preset by rememberSaveable { mutableStateOf(Accent.Blue) }
    val accent = preset.color(dark)
    val scheme = if (dark) LiquidColorSchemeDefaults.dark(accent) else LiquidColorSchemeDefaults.light(accent)
    val colors = if (dark) darkColorScheme(
        primary = accent, background = Color.Black, surface = Color(0xff1c1c1e),
        onSurface = Color.White, onSurfaceVariant = Color(0xff98989f), outlineVariant = Color(0xff38383a)
    ) else lightColorScheme(
        primary = accent, background = Color(0xfff5f5f7), surface = Color.White,
        onSurface = Color.Black, onSurfaceVariant = Color(0xff76767c), outlineVariant = Color(0xffd1d1d6)
    )
    val fontFamily = rememberPlaygroundFontFamily()
    val typography = remember(fontFamily) { playgroundTypography(fontFamily) }
    val hapticsPolicy = remember(hapticsPreset) {
        LiquidHapticsPolicy(
            enabled = hapticsPreset != LiquidHapticsPreset.Disabled,
            preset = hapticsPreset
        )
    }
    val edgeShadowBrushLight = remember {
        Brush.horizontalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.16f)))
    }
    val edgeShadowBrushDark = remember {
        Brush.horizontalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.34f)))
    }
    val edgeShadowBrush = if (dark) edgeShadowBrushDark else edgeShadowBrushLight
    MaterialTheme(colorScheme = colors, typography = typography) {
        LiquidTheme(
            isDark = dark,
            colorScheme = scheme,
            fontFamily = fontFamily,
            renderQuality = quality,
            hapticsPolicy = hapticsPolicy
        ) {
            SurfaceHost {
                val navStack = remember { mutableStateListOf<PlaygroundRoute>(PlaygroundRoute.Catalog) }
                var nav3PresetIndex by rememberSaveable { mutableIntStateOf(0) }
                var nav3VerticalMode by rememberSaveable { mutableIntStateOf(0) }
                val nav3Motion = remember(nav3PresetIndex) { nav3TransitionForPreset(nav3PresetIndex) }
                val verticalMotion = if (nav3VerticalMode == 1) OpalusPageTransitions.BottomPush else OpalusPageTransitions.Cover

                OpalusNavDisplay(
                    backStack = navStack,
                    onBack = { if (navStack.size > 1) navStack.removeAt(navStack.lastIndex) },
                    modifier = Modifier.fillMaxSize().opalusSwipeBack(),
                    transition = nav3Motion,
                    entryProvider = { route ->
                        when (route) {
                            is PlaygroundRoute.Nav3 -> NavEntry(route) {
                                val currentMotion = nav3TransitionForPreset(nav3PresetIndex)
                                Nav3LevelScreen(
                                    level = route.level,
                                    language = l,
                                    presetIndex = nav3PresetIndex,
                                    onPresetIndexChange = { nav3PresetIndex = it },
                                    motion = currentMotion,
                                    canSwipeBackHere = true,
                                    onPushNext = {
                                        if (navStack.lastOrNull() == route && route.level < 3) {
                                            navStack.add(PlaygroundRoute.Nav3(route.level + 1))
                                        }
                                    },
                                    onBack = {
                                        if (navStack.lastOrNull() == route && navStack.size > 1) {
                                            navStack.removeAt(navStack.lastIndex)
                                        }
                                    },
                                )
                            }

                            is PlaygroundRoute.Nav3Vertical -> NavEntry(
                                route,
                                metadata = OpalusNav3Metadata.transition(verticalMotion)
                            ) {
                                Nav3VerticalScreen(
                                    language = l,
                                    modeIndex = nav3VerticalMode,
                                    onModeIndexChange = { nav3VerticalMode = it },
                                    onOpenNested = {
                                        if (navStack.lastOrNull() == route && route.level < 3) {
                                            navStack.add(PlaygroundRoute.Nav3Vertical(route.level + 1))
                                        }
                                    },
                                    onBack = {
                                        if (navStack.lastOrNull() == route && navStack.size > 1) {
                                            navStack.removeAt(navStack.lastIndex)
                                        }
                                    }
                                )
                            }

                            PlaygroundRoute.Catalog -> NavEntry(route) {
                                val colors = MaterialTheme.colorScheme
                                val accent = preset.color(dark)
                                val edgeShadowBrush = if (dark) edgeShadowBrushDark else edgeShadowBrushLight
                                BoxWithConstraints(Modifier.fillMaxSize().background(colors.background).safeDrawingPadding().imePadding()) {
                    val split = maxWidth >= 760.dp
                    var renderedSection by rememberSaveable { mutableStateOf(initial?.section) }
                    var renderedSample by rememberSaveable { mutableStateOf(initial) }
                    var layer1Progress by remember { mutableFloatStateOf(if (initial?.section != null) 0f else 1f) }
                    var layer2Progress by remember { mutableFloatStateOf(if (initial != null) 0f else 1f) }
                    var containerWidthPx by remember { mutableFloatStateOf(1f) }
                    var isTransitioning by remember { mutableStateOf(false) }
                    var activeAnimJob by remember { mutableStateOf<Job?>(null) }
                    val swipeBackBlocker = remember { SwipeBackBlocker() }
                    val velocityTracker = remember { VelocityTracker() }
                    val swipeScope = rememberCoroutineScope()

                    LaunchedEffect(split) {
                        if (split && renderedSection == null) {
                            renderedSection = Section.Navigation
                            layer1Progress = 0f
                        }
                    }

                    val current = renderedSection ?: if (split) Section.Navigation else null
                    val canGoBack = renderedSample != null || (!split && renderedSection != null)

                    fun setActiveLayerProgress(progress: Float) {
                        if (isTransitioning) return
                        activeAnimJob?.cancel()
                        activeAnimJob = null
                        val clamped = progress.coerceIn(0f, 1f)
                        if (renderedSample != null) {
                            layer2Progress = clamped
                        } else if (!split && renderedSection != null) {
                            layer1Progress = clamped
                        }
                    }

                    fun activeLayerProgress(): Float = when {
                        renderedSample != null -> layer2Progress
                        !split && renderedSection != null -> layer1Progress
                        else -> 0f
                    }

                    fun pushSection(target: Section) {
                        activeAnimJob?.cancel()
                        isTransitioning = false
                        section = target
                        renderedSection = target
                        sample = null
                        renderedSample = null
                        layer2Progress = 1f
                        if (split) {
                            layer1Progress = 0f
                        } else {
                            layer1Progress = 1f
                            activeAnimJob = swipeScope.launch {
                                try {
                                    animate(
                                        initialValue = 1f,
                                        targetValue = 0f,
                                        animationSpec = tween(300, easing = CubicBezierEasing(.22f, .8f, .2f, 1f))
                                    ) { value, _ ->
                                        layer1Progress = value
                                    }
                                    layer1Progress = 0f
                                } finally {
                                    activeAnimJob = null
                                }
                            }
                        }
                    }

                    fun pushSample(targetSection: Section, targetSample: Sample) {
                        activeAnimJob?.cancel()
                        isTransitioning = false
                        section = targetSection
                        renderedSection = targetSection
                        layer1Progress = 0f
                        sample = targetSample
                        renderedSample = targetSample
                        layer2Progress = 1f
                        activeAnimJob = swipeScope.launch {
                            try {
                                animate(
                                    initialValue = 1f,
                                    targetValue = 0f,
                                    animationSpec = tween(300, easing = CubicBezierEasing(.22f, .8f, .2f, 1f))
                                ) { value, _ ->
                                    layer2Progress = value
                                }
                                layer2Progress = 0f
                            } finally {
                                activeAnimJob = null
                            }
                        }
                    }

                    fun cancelBack() {
                        if (!canGoBack || isTransitioning) return
                        activeAnimJob?.cancel()
                        val poppingSample = renderedSample != null
                        val start = (if (poppingSample) layer2Progress else layer1Progress).coerceIn(0f, 1f)
                        if (start <= 0.001f) {
                            if (poppingSample) layer2Progress = 0f else layer1Progress = 0f
                            activeAnimJob = null
                            return
                        }
                        activeAnimJob = swipeScope.launch {
                            try {
                                animate(
                                    initialValue = start,
                                    targetValue = 0f,
                                    animationSpec = spring(dampingRatio = 0.88f, stiffness = 440f)
                                ) { value, _ ->
                                    if (poppingSample) layer2Progress = value else layer1Progress = value
                                }
                                if (poppingSample) layer2Progress = 0f else layer1Progress = 0f
                            } finally {
                                activeAnimJob = null
                            }
                        }
                    }

                    fun commitBack() {
                        if (!canGoBack || isTransitioning) return
                        activeAnimJob?.cancel()
                        isTransitioning = true
                        val poppingSample = renderedSample != null
                        val start = (if (poppingSample) layer2Progress else layer1Progress).coerceIn(0f, 1f)
                        val durationMs = ((1f - start) * 220f).toInt().coerceIn(60, 220)
                        activeAnimJob = swipeScope.launch {
                            try {
                                animate(
                                    initialValue = start,
                                    targetValue = 1f,
                                    animationSpec = tween(durationMs, easing = CubicBezierEasing(.22f, .8f, .2f, 1f))
                                ) { value, _ ->
                                    if (poppingSample) layer2Progress = value else layer1Progress = value
                                }
                                if (poppingSample) {
                                    sample = null
                                    renderedSample = null
                                    layer2Progress = 1f
                                } else {
                                    section = null
                                    renderedSection = null
                                    layer1Progress = 1f
                                }
                            } catch (_: CancellationException) {
                                if (poppingSample) layer2Progress = 0f else layer1Progress = 0f
                            } finally {
                                activeAnimJob = null
                                isTransitioning = false
                            }
                        }
                    }

                    val back: () -> Unit = { commitBack() }
                    val catalogActive = navStack.size == 1
                    predictiveBackHandler(
                        catalogActive && canGoBack,
                        { progress -> setActiveLayerProgress(progress) },
                        { cancelBack() },
                        { commitBack() }
                    )
                    backHandler(catalogActive && canGoBack, back)
                    val directoryScroll = rememberScrollState()
                    val categoryScroll = Section.entries.associateWith { rememberScrollState() }
                    val settings: @Composable () -> Unit = {
                        val rail = if (split) Modifier.width(352.dp).padding(10.dp)
                            .shadow(12.dp, RoundedCornerShape(32.dp), ambientColor = Color.Black.copy(alpha = .10f),
                                spotColor = Color.Black.copy(alpha = .09f))
                            .background(if (dark) Color(0xff131315) else Color(0xffeeeef3))
                        else Modifier.fillMaxWidth().background(colors.background)
                        Column(rail.fillMaxHeight().padding(horizontal = 16.dp)) {
                            Column(Modifier.weight(1f).verticalScroll(directoryScroll)) {
                                Text(l("组件库", "Components", "コンポーネント", "구성 요소"),
                                    Modifier.padding(start = 6.dp, top = 24.dp, bottom = 4.dp), color = colors.onSurface,
                                    fontWeight = FontWeight.Bold, fontSize = 33.sp, lineHeight = 41.sp)
                                if (query.isBlank()) {
                                    Spacer(Modifier.height(16.dp))
                                    var menu by remember { mutableStateOf<Int?>(null) }
                                    fun optionRow(id: Int, title: String, value: String, options: List<String>,
                                                  swatches: List<Color>? = null, select: (Int) -> Unit) = LiquidListRow(
                                        title, leading = { SettingsIcon(id) }, onClick = { menu = id },
                                        trailing = {
                                            LiquidMenu(expanded = menu == id, onExpandedChange = { menu = if (it) id else null },
                                                anchor = LiquidMenuAnchor.TopEnd, triggerStyle = LiquidButtonStyle.Plain,
                                                triggerSize = LiquidButtonSize.Small, menuWidth = 206.dp,
                                                items = options.mapIndexed { i, name ->
                                                    LiquidMenuItem(name, selected = name == value, leadingIcon = swatches?.let { palette ->
                                                        { Box(Modifier.size(16.dp).background(palette[i], CircleShape)) }
                                                    }) { menu = null; select(i) }
                                                }) {
                                                if (swatches != null) Box(Modifier.size(16.dp).background(accent, CircleShape))
                                                Text(value, color = colors.onSurfaceVariant)
                                            }
                                        })
                                    val hapticsLabel: (LiquidHapticsPreset) -> String = { p ->
                                        when (p) {
                                            LiquidHapticsPreset.AppleNative -> l("iOS 原版", "Apple Native", "Apple標準", "Apple 기본")
                                            LiquidHapticsPreset.Expressive -> l("增强", "Expressive", "強調", "강조")
                                            LiquidHapticsPreset.Disabled -> l("关闭", "Off", "オフ", "끔")
                                        }
                                    }
                                    LiquidList(rows = listOf(
                                        LiquidListRow(l("深色模式", "Dark Mode", "ダークモード", "다크 모드"), leading = { SettingsIcon(9) },
                                            trailing = { LiquidToggle(dark, { dark = it }) }, onClick = { dark = !dark }),
                                        optionRow(10, l("语言", "Language", "言語", "언어"), l.label,
                                            Language.entries.map { it.label }) { l = Language.entries[it] },
                                        optionRow(11, l("渲染画质", "Quality", "画質", "화질"), quality.name,
                                            LiquidRenderQuality.entries.map { it.name }) { quality = LiquidRenderQuality.entries[it] },
                                        optionRow(13, l("触感反馈", "Haptics", "触覚", "햅틱"), hapticsLabel(hapticsPreset),
                                            LiquidHapticsPreset.entries.map(hapticsLabel)) { hapticsPreset = LiquidHapticsPreset.entries[it] },
                                        optionRow(12, l("主题色", "Accent", "テーマ色", "테마 색상"), preset.title(l),
                                            Accent.entries.map { it.title(l) }, Accent.entries.map { it.color(dark) }) { preset = Accent.entries[it] }
                                    ), dividerHorizontalPadding = 18.dp)
                                    Caption(l("组件分类", "Categories", "カテゴリ", "카테고리"))
                                    LiquidList(rows = listOf(
                                        LiquidListRow(
                                            title = "Navigation 3",
                                            leading = { SettingsIcon(0) },
                                            showChevron = true,
                                            onClick = {
                                                if (navStack.lastOrNull() == PlaygroundRoute.Catalog) {
                                                    navStack.add(PlaygroundRoute.Nav3(1))
                                                }
                                            }
                                        ),
                                        LiquidListRow(
                                            title = l("Navigation 3 · 上下滑动", "Navigation 3 · Vertical", "Navigation 3 · 垂直", "Navigation 3 · 수직"),
                                            leading = { SettingsIcon(1) },
                                            showChevron = true,
                                            onClick = {
                                                if (navStack.lastOrNull() == PlaygroundRoute.Catalog) {
                                                    navStack.add(PlaygroundRoute.Nav3Vertical(1))
                                                }
                                            }
                                        )
                                    ) + Section.entries.mapIndexed { i, category ->
                                        LiquidListRow(
                                            title = category.title(l),
                                            leading = { SettingsIcon(i) },
                                            showChevron = !split,
                                            trailing = if (split && current == category) {
                                                { Text("✓", color = colors.primary, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
                                            } else null,
                                            onClick = { pushSection(category) }
                                        )
                                    })
                                } else {
                                    val results = Sample.entries.filter {
                                        it.api.contains(query.trim(), true) || it.title(l).contains(query.trim(), true) ||
                                            it.section.title(l).contains(query.trim(), true)
                                    }
                                    Caption(l("搜索结果", "Results", "検索結果", "검색 결과"))
                                    if (results.isEmpty()) Text(l("没有匹配的组件", "No results", "該当なし", "결과 없음"), color = colors.onSurfaceVariant)
                                    ComponentList(results, l) { pushSample(it.section, it) }
                                }
                                Spacer(Modifier.height(18.dp))
                            }
                            LiquidSearchBar(query, { query = it }, Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 16.dp),
                                placeholder = l("搜索", "Search", "検索", "검색"),
                                cancelText = l("取消", "Cancel", "キャンセル", "취소"), height = 48.dp)
                        }
                    }
                    val renderPage: @Composable (Page) -> Unit = { page ->
                        val category = page.section
                        if (category == null) {
                            settings()
                        } else {
                            Column(Modifier.fillMaxSize().background(colors.background),
                                horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(Modifier.widthIn(max = 680.dp).fillMaxWidth().height(76.dp).padding(horizontal = 18.dp),
                                    contentAlignment = Alignment.Center) {
                                    if (!split || page.sample != null) {
                                        val description = l("返回", "Back", "戻る", "뒤로")
                                        LiquidIconButton(back, Modifier.align(Alignment.CenterStart).blockPredictiveBack().semantics { contentDescription = description }) {
                                            Chevron(reverse = true)
                                        }
                                        Text(page.sample?.title(l) ?: category.title(l), Modifier.padding(horizontal = 52.dp),
                                            color = colors.onSurface, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                                    } else {
                                        Text(category.title(l), Modifier.align(Alignment.BottomStart).padding(start = 6.dp, bottom = 4.dp),
                                            color = colors.onSurface, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                val item = page.sample
                                val scroll = if (item == null) categoryScroll.getValue(category) else rememberScrollState()
                                Column(Modifier.widthIn(max = 680.dp).fillMaxWidth().verticalScroll(scroll).padding(18.dp)) {
                                    if (item == null) {
                                        ComponentList(Sample.entries.filter { it.section == category }, l) { pushSample(category, it) }
                                    } else {
                                        Caption(item.api)
                                        Demo(item, l, back)
                                    }
                                    Spacer(Modifier.height(44.dp))
                                }
                            }
                        }
                    }
                    Row(Modifier.fillMaxSize()) {
                        if (split) settings()
                        CompositionLocalProvider(LocalSwipeBackBlocker provides swipeBackBlocker) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clipToBounds()
                                    .onSizeChanged { containerWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                                    .pointerInput(swipeBackBlocker) {
                                        awaitPointerEventScope {
                                            while (true) {
                                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                                if (event.changes.any { it.changedToDownIgnoreConsumed() }) {
                                                    swipeBackBlocker.blocked = false
                                                }
                                            }
                                        }
                                    }
                                    .pointerInput(canGoBack) {
                                        if (!canGoBack) return@pointerInput
                                        val commitVelocityPx = 500.dp.toPx()
                                        awaitEachGesture {
                                            val down = awaitFirstDown(requireUnconsumed = true, pass = PointerEventPass.Main)
                                            if (isTransitioning || swipeBackBlocker.blocked) return@awaitEachGesture
                                            val touchSlop = viewConfiguration.touchSlop
                                            var activated = false
                                            var aborted = false
                                            var totalDx = 0f
                                            while (!activated && !aborted) {
                                                val event = awaitPointerEvent(PointerEventPass.Main)
                                                val change = event.changes.firstOrNull { it.id == down.id } ?: run {
                                                    aborted = true
                                                    break
                                                }
                                                if (change.changedToUpIgnoreConsumed() || change.isConsumed || swipeBackBlocker.blocked) {
                                                    aborted = true
                                                    break
                                                }
                                                val dx = change.position.x - down.position.x
                                                val dy = change.position.y - down.position.y
                                                if (abs(dy) >= touchSlop && abs(dy) >= abs(dx)) {
                                                    aborted = true
                                                } else if (dx <= -touchSlop) {
                                                    aborted = true
                                                } else if (dx >= touchSlop && dx > abs(dy) * 1.35f) {
                                                    activated = true
                                                    totalDx = dx.coerceAtLeast(0f)
                                                    change.consume()
                                                }
                                            }
                                            if (!activated) return@awaitEachGesture
                                            velocityTracker.resetTracking()
                                            velocityTracker.addPosition(down.uptimeMillis, down.position)
                                            setActiveLayerProgress(totalDx / containerWidthPx)
                                            var settled = false
                                            try {
                                                var completed = false
                                                while (true) {
                                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                                    if (change.changedToUpIgnoreConsumed()) {
                                                        velocityTracker.addPosition(change.uptimeMillis, change.position)
                                                        change.consume()
                                                        completed = true
                                                        break
                                                    }
                                                    velocityTracker.addPosition(change.uptimeMillis, change.position)
                                                    totalDx = (change.position.x - down.position.x).coerceAtLeast(0f)
                                                    change.consume()
                                                    setActiveLayerProgress(totalDx / containerWidthPx)
                                                }
                                                settled = true
                                                if (completed) {
                                                    val velocityX = velocityTracker.calculateVelocity().x
                                                    val progress = activeLayerProgress()
                                                    if (progress >= 0.28f || velocityX >= commitVelocityPx) {
                                                        commitBack()
                                                    } else {
                                                        cancelBack()
                                                    }
                                                } else {
                                                    cancelBack()
                                                }
                                            } finally {
                                                if (!settled) cancelBack()
                                            }
                                        }
                                    }
                            ) {
                                // Layer 0: persistent settings page (single-pane mode)
                                if (!split) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .graphicsLayer {
                                                val p = if (renderedSection == null) 1f else layer1Progress.coerceIn(0f, 1f)
                                                translationX = if (renderedSection == null) 0f else -size.width * 0.25f * (1f - p)
                                            }
                                            .drawWithContent {
                                                if (renderedSection != null && layer1Progress <= 0.001f) {
                                                    return@drawWithContent
                                                }
                                                drawContent()
                                                if (renderedSection != null) {
                                                    val scrimAlpha = (if (dark) 0.24f else 0.14f) * (1f - layer1Progress.coerceIn(0f, 1f))
                                                    if (scrimAlpha > 0.001f) {
                                                        drawRect(Color.Black.copy(alpha = scrimAlpha))
                                                    }
                                                }
                                            }
                                    ) {
                                        settings()
                                    }
                                }
                                // Layer 1: persistent category list page
                                if (split || renderedSection != null) {
                                    val activeCat = renderedSection ?: Section.Navigation
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .graphicsLayer {
                                                translationX = when {
                                                    renderedSample != null -> -size.width * 0.25f * (1f - layer2Progress.coerceIn(0f, 1f))
                                                    !split -> size.width * layer1Progress.coerceIn(0f, 1f)
                                                    else -> 0f
                                                }
                                            }
                                            .drawWithContent {
                                                if (renderedSample != null && layer2Progress <= 0.001f) {
                                                    return@drawWithContent
                                                }
                                                drawContent()
                                                if (renderedSample != null) {
                                                    val scrimAlpha = (if (dark) 0.24f else 0.14f) * (1f - layer2Progress.coerceIn(0f, 1f))
                                                    if (scrimAlpha > 0.001f) {
                                                        drawRect(Color.Black.copy(alpha = scrimAlpha))
                                                    }
                                                } else if (!split && layer1Progress > 0.001f) {
                                                    val shadowW = 18.dp.toPx()
                                                    drawRect(
                                                        brush = edgeShadowBrush,
                                                        topLeft = Offset(-shadowW, 0f),
                                                        size = Size(shadowW, size.height),
                                                        alpha = (1f - layer1Progress.coerceIn(0f, 1f))
                                                    )
                                                }
                                            }
                                            .pointerInput(Unit) {}
                                    ) {
                                        renderPage(Page(activeCat, null))
                                    }
                                }
                                // Layer 2: active component demo page
                                val activeSample = renderedSample
                                if (activeSample != null) {
                                    val activeCat = renderedSection ?: activeSample.section
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .graphicsLayer {
                                                translationX = size.width * layer2Progress.coerceIn(0f, 1f)
                                            }
                                            .drawWithContent {
                                                drawContent()
                                                if (layer2Progress > 0.001f) {
                                                    val shadowW = 18.dp.toPx()
                                                    drawRect(
                                                        brush = edgeShadowBrush,
                                                        topLeft = Offset(-shadowW, 0f),
                                                        size = Size(shadowW, size.height),
                                                        alpha = (1f - layer2Progress.coerceIn(0f, 1f))
                                                    )
                                                }
                                            }
                                            .pointerInput(Unit) {}
                                    ) {
                                        key(activeSample) {
                                            renderPage(Page(activeCat, activeSample))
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
                )
            }
        }
    }
}

private sealed interface PlaygroundRoute {
    data object Catalog : PlaygroundRoute
    data class Nav3(val level: Int) : PlaygroundRoute
    data class Nav3Vertical(val level: Int) : PlaygroundRoute
}

@Composable
private fun ComponentList(samples: List<Sample>, l: Language, select: (Sample) -> Unit) {
    LiquidList(
        rows = samples.map { sample ->
            LiquidListRow(title = sample.title(l), subtitle = sample.api, showChevron = true, onClick = { select(sample) })
        },
        modifier = Modifier.blockPredictiveBack()
    )
}

@Composable
internal fun Caption(text: String) {
    Text(text, Modifier.padding(start = 16.dp, top = 20.dp, bottom = 9.dp),
        fontSize = 15.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
internal fun Chevron(reverse: Boolean = false) {
    val color = if (reverse) MaterialTheme.colorScheme.onSurface else LocalContentColor.current.copy(alpha = .55f)
    Canvas(Modifier.size(if (reverse) 22.dp else 18.dp)) {
        val dx = (if (reverse) 7 else -6).dp.toPx()
        val tip = center - Offset(dx / 2, 0f)
        for (sign in listOf(-1, 1)) drawLine(color, tip, tip + Offset(dx, sign * dx),
            (if (reverse) 2.6f else 2f).dp.toPx(), StrokeCap.Round)
    }
}

private val iconColors = listOf(0xff007aff, 0xffff9500, 0xff34c759, 0xff5856d6, 0xff8e8e93, 0xffff3b30,
    0xffaf52de, 0xff32ade6, 0xff007aff, 0xff363647, 0xff007aff, 0xff5856d6, 0xffff2d55, 0xffff6b35)

@Composable
internal fun SettingsIcon(id: Int) {
    Canvas(Modifier.size(32.dp).background(Color(iconColors[id]), RoundedCornerShape(9.dp))) {
        val u = size.width / 30f
        val white = Color.White
        fun line(a: Int, b: Int, x: Int, y: Int) = drawLine(white, Offset(a*u,b*u), Offset(x*u,y*u), 1.9f*u, StrokeCap.Round)
        fun ring(r: Int) = drawCircle(white, r*u, style = androidx.compose.ui.graphics.drawscope.Stroke(1.8f*u))
        when (id) {
            0 -> {
                val arrow = androidx.compose.ui.graphics.Path().apply {
                    moveTo(5*u,14*u); lineTo(24*u,6*u); lineTo(16*u,25*u); lineTo(14*u,16*u); close()
                }
                drawPath(arrow,white)
            }
            1 -> { ring(8); drawCircle(white, 4*u) }
            2 -> for (y in listOf(10,20)) {
                line(6,y,24,y); drawCircle(white,3*u,Offset((if (y == 10) 12 else 19)*u,y*u))
            }
            3 -> { line(7,15,12,20); line(12,20,23,9) }
            4 -> for (y in listOf(9,15,21)) { line(7,y,8,y); line(12,y,23,y) }
            5 -> { ring(9); line(15,10,15,15); line(15,20,15,20) }
            6, 8, 11 -> {
                drawRoundRect(white, Offset(6*u,8*u), androidx.compose.ui.geometry.Size(18*u,14*u),
                    androidx.compose.ui.geometry.CornerRadius(3*u), style = androidx.compose.ui.graphics.drawscope.Stroke(1.8f*u))
                when (id) {
                    6 -> line(6,13,24,13)
                    8 -> line(12,8,12,22)
                    else -> { line(9,19,14,14); line(14,14,19,19) }
                }
            }
            7 -> { ring(8); drawCircle(white, 2*u, Offset(12*u,12*u)) }
            9 -> { drawCircle(white,9*u); drawCircle(Color(iconColors[id]),8*u,Offset(19*u,11*u)) }
            12 -> { ring(9); drawCircle(white, 4*u); line(15,6,15,11); line(19,15,24,15) }
            10 -> { ring(9); line(6,15,24,15); line(15,6,15,24); line(9,10,21,10); line(9,20,21,20) }
            13 -> {
                drawRoundRect(white, Offset(11*u,7*u), androidx.compose.ui.geometry.Size(8*u,16*u),
                    androidx.compose.ui.geometry.CornerRadius(2*u), style = androidx.compose.ui.graphics.drawscope.Stroke(1.8f*u))
                line(7,11,7,19); line(23,11,23,19); line(4,13,4,17); line(26,13,26,17)
            }
        }
    }
}
