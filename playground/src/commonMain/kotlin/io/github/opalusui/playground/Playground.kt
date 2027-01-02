package io.github.opalusui.playground

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavEntry
import io.github.opalusui.opalus.ui.navigation.LocalOpalusBackGesture
import io.github.opalusui.opalus.ui.adapter.nav3.OpalusNav3Metadata
import io.github.opalusui.opalus.ui.adapter.nav3.OpalusNavDisplay
import io.github.opalusui.opalus.ui.navigation.excludeSwipeBack
import io.github.opalusui.opalus.ui.navigation.opalusSwipeBack
import io.github.opalusui.opalus.ui.navigation.opalusTransition
import io.github.opalusui.opalus.ui.animation.OpalusPageTransition
import io.github.opalusui.opalus.ui.animation.OpalusPageTransitions
import io.github.opalusui.opalus.ui.navigation.OpalusGestureInterruption
import io.github.opalusui.opalus.ui.navigation.OpalusInterruptionProgressBasis
import io.github.opalusui.opalus.ui.liquid.controls.*
import io.github.opalusui.opalus.ui.liquid.foundation.*
import io.github.opalusui.opalus.ui.surface.SurfaceHost
import io.github.opalusui.playground.resources.Res
import io.github.opalusui.playground.resources.noto_sans_sc_vf
import org.jetbrains.compose.resources.Font

internal fun Modifier.blockPredictiveBack(): Modifier = excludeSwipeBack()

/**
 * Playground-wide interruption policy: rejects gesture/system-back takeover during the
 * final 20% of exit animation visual progress (`visualProgress >= 0.8f`).
 */
internal val PlaygroundExitTailBlockedInterruption = OpalusGestureInterruption.blockMargins(
    exitEnd = 0.2f,
    basis = OpalusInterruptionProgressBasis.Visual,
)

internal fun OpalusPageTransition.withPlaygroundInterruption(): OpalusPageTransition =
    copy(interruption = PlaygroundExitTailBlockedInterruption)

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
private fun Nav3BackBridge(
    enabled: Boolean,
    onBack: () -> Unit,
    predictiveBackHandler: @Composable (
        enabled: Boolean,
        onProgress: (Float) -> Unit,
        onCancel: () -> Unit,
        onCommit: () -> Unit
    ) -> Unit,
    backHandler: @Composable (Boolean, () -> Unit) -> Unit,
) {
    val gesture = LocalOpalusBackGesture.current
    predictiveBackHandler(
        enabled,
        { progress ->
            if (!gesture.isActive) gesture.start()
            gesture.progress(progress)
        },
        { gesture.cancel() },
        {
            if (gesture.isActive) gesture.commit() else onBack()
        }
    )
    backHandler(enabled, onBack)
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

    MaterialTheme(colorScheme = colors, typography = typography) {
        LiquidTheme(
            isDark = dark,
            colorScheme = scheme,
            fontFamily = fontFamily,
            renderQuality = quality,
            hapticsPolicy = hapticsPolicy
        ) {
            SurfaceHost {
                var motionScale by rememberSaveable { mutableFloatStateOf(1f) }
                var hideSourceWhileOpen by rememberSaveable { mutableStateOf(true) }
                var nextLayerId by rememberSaveable { mutableIntStateOf(1) }
                var swipeThresholdIndex by rememberSaveable { mutableIntStateOf(1) }
                val swipeThresholds = remember { listOf(0.20f, 0.35f, 0.50f) }
                val swipeThreshold = swipeThresholds[swipeThresholdIndex.coerceIn(0, swipeThresholds.lastIndex)]
                val currentSwipeThreshold by rememberUpdatedState(swipeThreshold)
                val navMotion = OpalusPageTransitions.Ios.Push.withPlaygroundInterruption()

                BoxWithConstraints(
                    Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).safeDrawingPadding().imePadding()
                ) {
                    val split = maxWidth >= 760.dp
                    val currentSplit by rememberUpdatedState(split)
                    val navStack = remember {
                        mutableStateListOf<PlaygroundRoute>().apply {
                            if (split) {
                                if (initial != null) {
                                    add(PlaygroundRoute.Category(initial.section))
                                    add(PlaygroundRoute.Component(initial.section, initial))
                                } else {
                                    add(PlaygroundRoute.Category(Section.Navigation))
                                }
                            } else {
                                add(PlaygroundRoute.Settings)
                                if (initial != null) {
                                    add(PlaygroundRoute.Category(initial.section))
                                    add(PlaygroundRoute.Component(initial.section, initial))
                                }
                            }
                        }
                    }

                    LaunchedEffect(split) {
                        if (split) {
                            navStack.removeAll { it is PlaygroundRoute.Settings }
                            if (navStack.isEmpty()) {
                                navStack.add(PlaygroundRoute.Category(Section.Navigation))
                            }
                        } else {
                            if (navStack.firstOrNull() != PlaygroundRoute.Settings) {
                                navStack.add(0, PlaygroundRoute.Settings)
                            }
                        }
                    }

                    val popBack: () -> Unit = {
                        if (navStack.size > 1) {
                            navStack.removeAt(navStack.lastIndex)
                        }
                    }

                    fun openSection(category: Section) {
                        if (currentSplit) {
                            if (navStack.size == 1 && (navStack[0] as? PlaygroundRoute.Category)?.section == category) return
                            navStack.clear()
                            navStack.add(PlaygroundRoute.Category(category))
                        } else {
                            while (navStack.size > 1) navStack.removeAt(navStack.lastIndex)
                            navStack.add(PlaygroundRoute.Category(category))
                        }
                    }

                    fun openSample(targetSection: Section, targetSample: Sample) {
                        val last = navStack.lastOrNull()
                        if (last is PlaygroundRoute.Component && last.sample == targetSample) return
                        if (last is PlaygroundRoute.Category && last.section == targetSection) {
                            navStack.add(PlaygroundRoute.Component(targetSection, targetSample))
                        } else {
                            navStack.clear()
                            if (!currentSplit) navStack.add(PlaygroundRoute.Settings)
                            navStack.add(PlaygroundRoute.Category(targetSection))
                            navStack.add(PlaygroundRoute.Component(targetSection, targetSample))
                        }
                    }

                    fun PlaygroundRoute.isTransitionShowcase(): Boolean =
                        this is PlaygroundRoute.Nav3Hub ||
                            this is PlaygroundRoute.TransitionLayer ||
                            this is PlaygroundRoute.HandoffLab ||
                            this is PlaygroundRoute.IosPosterDetail ||
                            this is PlaygroundRoute.IosStillDetail ||
                            this is PlaygroundRoute.IosFilmDetail ||
                            this is PlaygroundRoute.IosZoomGallery ||
                            this is PlaygroundRoute.IosBackdropGallery

                    fun openNav3() {
                        val inNav3 = navStack.lastOrNull()?.isTransitionShowcase() == true
                        if (inNav3) return
                        if (currentSplit) {
                            navStack.clear()
                            navStack.add(PlaygroundRoute.Nav3Hub)
                        } else {
                            while (navStack.size > 1) navStack.removeAt(navStack.lastIndex)
                            navStack.add(PlaygroundRoute.Nav3Hub)
                        }
                    }

                    fun pushTransitionLayer(
                        item: TransitionShowcaseItem,
                        depth: Int,
                        sourceId: String?,
                        isRandomMode: Boolean,
                    ) {
                        val id = nextLayerId++
                        navStack.add(
                            PlaygroundRoute.TransitionLayer(
                                id = id,
                                item = item,
                                depth = depth,
                                sourceId = sourceId,
                                isRandomMode = isRandomMode,
                            )
                        )
                    }

                    val directoryScroll = rememberScrollState()
                    val categoryScroll = Section.entries.associateWith { rememberScrollState() }

                    val settings: @Composable () -> Unit = {
                        val themeColors = MaterialTheme.colorScheme
                        val currentAccent = preset.color(dark)
                        val isSplit = currentSplit
                        val activeSection = when (val top = navStack.lastOrNull()) {
                            is PlaygroundRoute.Category -> top.section
                            is PlaygroundRoute.Component -> top.section
                            else -> null
                        }
                        val activeNav3 = navStack.lastOrNull()?.isTransitionShowcase() == true
                        // Keep the trailing edge flush with the navigation host so it receives edge swipes.
                        val rail = if (isSplit) Modifier.width(342.dp).padding(start = 10.dp, top = 10.dp, bottom = 10.dp)
                            .shadow(12.dp, RoundedCornerShape(32.dp), ambientColor = Color.Black.copy(alpha = .10f),
                                spotColor = Color.Black.copy(alpha = .09f))
                            .background(if (dark) Color(0xff131315) else Color(0xffeeeef3))
                        else Modifier.fillMaxWidth().background(themeColors.background)
                        Column(rail.fillMaxHeight().padding(horizontal = 16.dp)) {
                            Column(Modifier.weight(1f).verticalScroll(directoryScroll)) {
                                Text(l("组件库", "Components", "コンポーネント", "구성 요소"),
                                    Modifier.padding(start = 6.dp, top = 24.dp, bottom = 4.dp), color = themeColors.onSurface,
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
                                                if (swatches != null) Box(Modifier.size(16.dp).background(currentAccent, CircleShape))
                                                Text(value, color = themeColors.onSurfaceVariant)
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
                                            showChevron = !isSplit,
                                            trailing = if (isSplit && activeNav3) {
                                                { CheckIcon(themeColors.primary) }
                                            } else null,
                                            onClick = { openNav3() }
                                        )
                                    ) + Section.entries.mapIndexed { i, category ->
                                        LiquidListRow(
                                            title = category.title(l),
                                            leading = { SettingsIcon(i) },
                                            showChevron = !isSplit,
                                            trailing = if (isSplit && activeSection == category) {
                                                { CheckIcon(themeColors.primary) }
                                            } else null,
                                            onClick = { openSection(category) }
                                        )
                                    })
                                } else {
                                    val results = Sample.entries.filter {
                                        it.api.contains(query.trim(), true) || it.title(l).contains(query.trim(), true) ||
                                            it.section.title(l).contains(query.trim(), true)
                                    }
                                    Caption(l("搜索结果", "Results", "検索結果", "검색 결과"))
                                    if (results.isEmpty()) Text(l("没有匹配的组件", "No results", "該当なし", "결과 없음"), color = themeColors.onSurfaceVariant)
                                    ComponentList(results, l) { openSample(it.section, it) }
                                }
                                Spacer(Modifier.height(18.dp))
                            }
                            LiquidSearchBar(query, { query = it }, Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 16.dp),
                                placeholder = l("搜索", "Search", "検索", "검색"),
                                cancelText = l("取消", "Cancel", "キャンセル", "취소"), height = 48.dp)
                        }
                    }

                    Row(Modifier.fillMaxSize()) {
                        if (split) settings()
                        Box(Modifier.weight(1f).fillMaxHeight().clipToBounds()) {
                            val isTransitionDemoActive = navStack.any { it.isTransitionShowcase() }
                            val showcaseExitFade = remember {
                                opalusTransition {
                                    motion = tween(280, easing = FastOutSlowInEasing)
                                    exitMotion = tween(280, easing = FastOutSlowInEasing)
                                    foreground { alpha = progress }
                                    background { alpha = 1f }
                                    gesture { interruption = PlaygroundExitTailBlockedInterruption }
                                }
                            }
                            OpalusNavDisplay(
                                backStack = navStack,
                                onBack = popBack,
                                modifier = Modifier.fillMaxSize().opalusSwipeBack(threshold = swipeThreshold),
                                transition = navMotion,
                                transitionSpec = { from, to ->
                                    if (from != null && from.isTransitionShowcase() && !to.isTransitionShowcase()) {
                                        showcaseExitFade
                                    } else {
                                        null
                                    }
                                },
                                durationScale = if (isTransitionDemoActive) motionScale else 1f,
                                entryProvider = { route ->
                                    when (route) {
                                        PlaygroundRoute.Settings -> NavEntry(route) {
                                            if (navStack.lastOrNull() == route) {
                                                Nav3BackBridge(false, popBack, predictiveBackHandler, backHandler)
                                            }
                                            settings()
                                        }

                                        is PlaygroundRoute.Category -> NavEntry(
                                            route,
                                            metadata = if (currentSplit) OpalusNav3Metadata.transition(OpalusPageTransitions.Crossfade.withPlaygroundInterruption()) else emptyMap()
                                        ) {
                                            val themeColors = MaterialTheme.colorScheme
                                            val isSplit = currentSplit
                                            val canGoBack = navStack.size > 1
                                            if (navStack.lastOrNull() == route) {
                                                Nav3BackBridge(canGoBack, popBack, predictiveBackHandler, backHandler)
                                            }
                                            val category = route.section
                                            Column(
                                                Modifier.fillMaxSize().background(themeColors.background),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Box(
                                                    Modifier.widthIn(max = 680.dp).fillMaxWidth().height(76.dp).padding(horizontal = 18.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (!isSplit) {
                                                        val description = l("返回", "Back", "戻る", "뒤로")
                                                        LiquidIconButton(
                                                            popBack,
                                                            Modifier.align(Alignment.CenterStart).excludeSwipeBack()
                                                                .semantics { contentDescription = description }
                                                        ) { Chevron(reverse = true) }
                                                        Text(
                                                            category.title(l),
                                                            Modifier.padding(horizontal = 52.dp),
                                                            color = themeColors.onSurface,
                                                            fontSize = 18.sp,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                    } else {
                                                        Text(
                                                            category.title(l),
                                                            Modifier.align(Alignment.BottomStart).padding(start = 6.dp, bottom = 4.dp),
                                                            color = themeColors.onSurface,
                                                            fontSize = 32.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                                val scroll = categoryScroll.getValue(category)
                                                Column(Modifier.widthIn(max = 680.dp).fillMaxWidth().verticalScroll(scroll).padding(18.dp)) {
                                                    ComponentList(Sample.entries.filter { it.section == category }, l) {
                                                        openSample(category, it)
                                                    }
                                                    Spacer(Modifier.height(44.dp))
                                                }
                                            }
                                        }

                                        is PlaygroundRoute.Component -> NavEntry(route) {
                                            val themeColors = MaterialTheme.colorScheme
                                            val canGoBack = navStack.size > 1
                                            if (navStack.lastOrNull() == route) {
                                                Nav3BackBridge(canGoBack, popBack, predictiveBackHandler, backHandler)
                                            }
                                            val item = route.sample
                                            LiquidBackdropBox(
                                                Modifier.fillMaxSize(),
                                                background = {
                                                    Box(Modifier.matchParentSize().background(themeColors.background))
                                                }
                                            ) { backdrop ->
                                                ProvideLiquidBackdrop(backdrop) {
                                                    Column(
                                                        Modifier.fillMaxSize(),
                                                        horizontalAlignment = Alignment.CenterHorizontally
                                                    ) {
                                                        Box(
                                                            Modifier.widthIn(max = 680.dp).fillMaxWidth().height(76.dp).padding(horizontal = 18.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            val description = l("返回", "Back", "戻る", "뒤로")
                                                            LiquidIconButton(
                                                                popBack,
                                                                Modifier.align(Alignment.CenterStart).excludeSwipeBack()
                                                                    .semantics { contentDescription = description }
                                                            ) { Chevron(reverse = true) }
                                                            Text(
                                                                item.title(l),
                                                                Modifier.padding(horizontal = 52.dp),
                                                                color = themeColors.onSurface,
                                                                fontSize = 18.sp,
                                                                fontWeight = FontWeight.SemiBold
                                                            )
                                                        }
                                                        Column(
                                                            Modifier.widthIn(max = 680.dp).fillMaxWidth().weight(1f)
                                                                .verticalScroll(rememberScrollState()).padding(18.dp)
                                                        ) {
                                                            Caption(item.api)
                                                            Demo(item, l, popBack)
                                                            Spacer(Modifier.height(44.dp))
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        PlaygroundRoute.HandoffLab -> NavEntry(route) {
                                            if (navStack.lastOrNull() == route) {
                                                Nav3BackBridge(true, popBack, predictiveBackHandler, backHandler)
                                            }
                                            HandoffLab(l, motionScale, { motionScale = it }, popBack)
                                        }

                                        PlaygroundRoute.Nav3Hub -> NavEntry(
                                            route,
                                            metadata = if (currentSplit) {
                                                OpalusNav3Metadata.transition(OpalusPageTransitions.Crossfade.withPlaygroundInterruption())
                                            } else emptyMap()
                                        ) {
                                            val canGoBack = navStack.size > 1
                                            if (navStack.lastOrNull() == route) {
                                                Nav3BackBridge(canGoBack, popBack, predictiveBackHandler, backHandler)
                                            }
                                            Nav3HubScreen(
                                                onOpenHandoff = {
                                                    if (navStack.lastOrNull() == route) navStack.add(PlaygroundRoute.HandoffLab)
                                                },
                                                language = l,
                                                motionScale = motionScale,
                                                onMotionScaleChange = { motionScale = it },
                                                hideSourceWhileOpen = hideSourceWhileOpen,
                                                onHideSourceWhileOpenChange = { hideSourceWhileOpen = it },
                                                thresholdIndex = swipeThresholdIndex,
                                                onThresholdIndexChange = { swipeThresholdIndex = it },
                                                showBackButton = canGoBack,
                                                onBack = popBack,
                                                onOpenEffect = { item, sourceId ->
                                                    if (navStack.lastOrNull() == route) {
                                                        pushTransitionLayer(
                                                            item = item,
                                                            depth = 1,
                                                            sourceId = if (item.transition.supportsSourceMorph) sourceId else null,
                                                            isRandomMode = false,
                                                        )
                                                    }
                                                },
                                                onOpenRandom = { sourceId ->
                                                    if (navStack.lastOrNull() == route) {
                                                        val picked = TransitionShowcaseItem.random()
                                                        pushTransitionLayer(
                                                            item = picked,
                                                            depth = 1,
                                                            sourceId = if (picked.transition.supportsSourceMorph) sourceId else null,
                                                            isRandomMode = true,
                                                        )
                                                    }
                                                },
                                                onOpenIosZoom = {
                                                    if (navStack.lastOrNull() == route) navStack.add(PlaygroundRoute.IosZoomGallery)
                                                },
                                                onOpenIosBackdrop = {
                                                    if (navStack.lastOrNull() == route) {
                                                        navStack.add(PlaygroundRoute.IosBackdropGallery(nextLayerId++))
                                                    }
                                                },
                                            )
                                        }

                                        PlaygroundRoute.IosZoomGallery -> NavEntry(route) {
                                            if (navStack.lastOrNull() == route) {
                                                Nav3BackBridge(true, popBack, predictiveBackHandler, backHandler)
                                            }
                                            IosZoomGalleryScreen(
                                                l = l,
                                                motionScale = motionScale,
                                                onMotionScaleChange = { motionScale = it },
                                                onBack = popBack,
                                                onOpenPoster = { index, sourceId, dismissUp ->
                                                    if (navStack.lastOrNull() == route) {
                                                        val prefix = if (dismissUp) "poster_up" else "poster"
                                                        navStack.add(PlaygroundRoute.IosPosterDetail(nextLayerId++, index, prefix, sourceId, dismissUp))
                                                    }
                                                },
                                                onOpenStill = { index, sourceId, dismissUp ->
                                                    if (navStack.lastOrNull() == route) {
                                                        navStack.add(PlaygroundRoute.IosStillDetail(nextLayerId++, index, sourceId, dismissUp))
                                                    }
                                                },
                                                onOpenFilm = { index, sourceId, dismissUp ->
                                                    if (navStack.lastOrNull() == route) {
                                                        navStack.add(PlaygroundRoute.IosFilmDetail(nextLayerId++, index, sourceId, dismissUp))
                                                    }
                                                },
                                            )
                                        }

                                        is PlaygroundRoute.IosPosterDetail -> NavEntry(
                                            route,
                                            metadata = OpalusNav3Metadata.transition(
                                                OpalusPageTransitions.Ios.Zoom.withPlaygroundInterruption().copy(
                                                    direction = if (route.dismissUp) io.github.opalusui.opalus.ui.animation.SwipeDirection.Up
                                                    else io.github.opalusui.opalus.ui.animation.SwipeDirection.Down,
                                                    hideTransitionSource = hideSourceWhileOpen,
                                                )
                                            ) + OpalusNav3Metadata.source(route.sourceId) + if (route.sourcePrefix == "backdrop") {
                                                OpalusNav3Metadata.zoomFallback(centerX = 0.5f, centerY = 0.5f)
                                            } else emptyMap(),
                                        ) {
                                            val canGoBack = navStack.size > 1
                                            if (navStack.lastOrNull() == route) {
                                                Nav3BackBridge(canGoBack, popBack, predictiveBackHandler, backHandler)
                                            }
                                            IosPosterDetailScreen(
                                                routeId = route.id,
                                                initialIndex = route.index,
                                                sourcePrefix = route.sourcePrefix,
                                                dismissUp = route.dismissUp,
                                                motionScale = motionScale,
                                                onMotionScaleChange = { motionScale = it },
                                                language = l,
                                                onOpenAnother = { idx, nestedSourceId ->
                                                    if (navStack.lastOrNull() == route) {
                                                        navStack.add(
                                                            PlaygroundRoute.IosPosterDetail(
                                                                id = nextLayerId++,
                                                                index = idx,
                                                                sourcePrefix = "poster_nested_${route.id}",
                                                                sourceId = nestedSourceId,
                                                                dismissUp = route.dismissUp,
                                                            )
                                                        )
                                                    }
                                                },
                                                onBack = popBack,
                                            )
                                        }

                                        is PlaygroundRoute.IosStillDetail -> NavEntry(
                                            route,
                                            metadata = OpalusNav3Metadata.transition(
                                                OpalusPageTransitions.Ios.Zoom.withPlaygroundInterruption().copy(
                                                    direction = if (route.dismissUp) io.github.opalusui.opalus.ui.animation.SwipeDirection.Up
                                                    else io.github.opalusui.opalus.ui.animation.SwipeDirection.Down,
                                                    hideTransitionSource = hideSourceWhileOpen,
                                                )
                                            ) + OpalusNav3Metadata.source(route.sourceId),
                                        ) {
                                            val canGoBack = navStack.size > 1
                                            if (navStack.lastOrNull() == route) {
                                                Nav3BackBridge(canGoBack, popBack, predictiveBackHandler, backHandler)
                                            }
                                            IosStillDetailScreen(
                                                routeId = route.id,
                                                posterIndex = route.index,
                                                dismissUp = route.dismissUp,
                                                motionScale = motionScale,
                                                onMotionScaleChange = { motionScale = it },
                                                language = l,
                                                onOpenAnother = { nestedSourceId ->
                                                    if (navStack.lastOrNull() == route) {
                                                        navStack.add(
                                                            PlaygroundRoute.IosStillDetail(
                                                                id = nextLayerId++,
                                                                index = route.index,
                                                                sourceId = nestedSourceId,
                                                                dismissUp = route.dismissUp,
                                                            )
                                                        )
                                                    }
                                                },
                                                onBack = popBack,
                                            )
                                        }

                                        is PlaygroundRoute.IosFilmDetail -> NavEntry(
                                            route,
                                            metadata = OpalusNav3Metadata.transition(
                                                OpalusPageTransitions.Ios.Zoom.withPlaygroundInterruption().copy(
                                                    direction = if (route.dismissUp) io.github.opalusui.opalus.ui.animation.SwipeDirection.Up
                                                    else io.github.opalusui.opalus.ui.animation.SwipeDirection.Down,
                                                    hideTransitionSource = hideSourceWhileOpen,
                                                )
                                            ) + OpalusNav3Metadata.source(route.sourceId),
                                        ) {
                                            val canGoBack = navStack.size > 1
                                            if (navStack.lastOrNull() == route) {
                                                Nav3BackBridge(canGoBack, popBack, predictiveBackHandler, backHandler)
                                            }
                                            IosFilmDetailScreen(
                                                routeId = route.id,
                                                posterIndex = route.index,
                                                dismissUp = route.dismissUp,
                                                motionScale = motionScale,
                                                onMotionScaleChange = { motionScale = it },
                                                language = l,
                                                onOpenAnother = { nestedSourceId ->
                                                    if (navStack.lastOrNull() == route) {
                                                        navStack.add(
                                                            PlaygroundRoute.IosFilmDetail(
                                                                id = nextLayerId++,
                                                                index = route.index,
                                                                sourceId = nestedSourceId,
                                                                dismissUp = route.dismissUp,
                                                            )
                                                        )
                                                    }
                                                },
                                                onBack = popBack,
                                            )
                                        }

                                        is PlaygroundRoute.IosBackdropGallery -> NavEntry(
                                            route,
                                            metadata = OpalusNav3Metadata.transition(OpalusPageTransitions.Ios.Push.withPlaygroundInterruption()),
                                        ) {
                                            val canGoBack = navStack.size > 1
                                            if (navStack.lastOrNull() == route) {
                                                Nav3BackBridge(canGoBack, popBack, predictiveBackHandler, backHandler)
                                            }
                                            IosBackdropGalleryScreen(
                                                language = l,
                                                motionScale = motionScale,
                                                onMotionScaleChange = { motionScale = it },
                                                onOpenPoster = { index, sourceId ->
                                                    if (navStack.lastOrNull() == route) {
                                                        navStack.add(PlaygroundRoute.IosPosterDetail(nextLayerId++, index, "backdrop", sourceId))
                                                    }
                                                },
                                                onBack = popBack,
                                            )
                                        }

                                        is PlaygroundRoute.TransitionLayer -> NavEntry(
                                            route,
                                            metadata = run {
                                                val effectiveTr = route.item.transition.copy(
                                                    hideTransitionSource = hideSourceWhileOpen,
                                                ).withPlaygroundInterruption()
                                                val transMeta = OpalusNav3Metadata.transition(effectiveTr) +
                                                    if (route.sourceId != null && effectiveTr.supportsSourceMorph) {
                                                        OpalusNav3Metadata.source(route.sourceId)
                                                    } else emptyMap()
                                                transMeta
                                            }
                                        ) {
                                            val canGoBack = navStack.size > 1
                                            if (navStack.lastOrNull() == route) {
                                                Nav3BackBridge(canGoBack, popBack, predictiveBackHandler, backHandler)
                                            }
                                            TransitionDemoScreen(
                                                routeId = route.id,
                                                item = route.item,
                                                depth = route.depth,
                                                isRandomMode = route.isRandomMode,
                                                language = l,
                                                motionScale = motionScale,
                                                onMotionScaleChange = { motionScale = it },
                                                onStackSameOrRandom = { sourceId ->
                                                    if (navStack.lastOrNull() == route) {
                                                        val nextItem = if (route.isRandomMode) {
                                                            TransitionShowcaseItem.random(exclude = route.item)
                                                        } else {
                                                            route.item
                                                        }
                                                        pushTransitionLayer(
                                                            item = nextItem,
                                                            depth = route.depth + 1,
                                                            sourceId = if (nextItem.transition.supportsSourceMorph) sourceId else null,
                                                            isRandomMode = route.isRandomMode,
                                                        )
                                                    }
                                                },
                                                onStackRandom = { sourceId ->
                                                    if (navStack.lastOrNull() == route) {
                                                        val nextItem = TransitionShowcaseItem.random(exclude = route.item)
                                                        pushTransitionLayer(
                                                            item = nextItem,
                                                            depth = route.depth + 1,
                                                            sourceId = if (nextItem.transition.supportsSourceMorph) sourceId else null,
                                                            isRandomMode = true,
                                                        )
                                                    }
                                                },
                                                onBack = {
                                                    if (navStack.lastOrNull() == route && navStack.size > 1) {
                                                        navStack.removeAt(navStack.lastIndex)
                                                    }
                                                },
                                            )
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

private sealed interface PlaygroundRoute {
    data object Settings : PlaygroundRoute
    data class Category(val section: Section) : PlaygroundRoute
    data class Component(val section: Section, val sample: Sample) : PlaygroundRoute
    data object HandoffLab : PlaygroundRoute
    data object Nav3Hub : PlaygroundRoute
    data object IosZoomGallery : PlaygroundRoute
    data class TransitionLayer(
        val id: Int,
        val item: TransitionShowcaseItem,
        val depth: Int,
        val sourceId: String?,
        val isRandomMode: Boolean,
    ) : PlaygroundRoute
    data class IosPosterDetail(val id: Int, val index: Int, val sourcePrefix: String, val sourceId: String, val dismissUp: Boolean = false) : PlaygroundRoute
    data class IosStillDetail(val id: Int, val index: Int, val sourceId: String, val dismissUp: Boolean = false) : PlaygroundRoute
    data class IosFilmDetail(val id: Int, val index: Int, val sourceId: String, val dismissUp: Boolean = false) : PlaygroundRoute
    data class IosBackdropGallery(val id: Int) : PlaygroundRoute
}

@Composable
private fun ComponentList(samples: List<Sample>, l: Language, select: (Sample) -> Unit) {
    LiquidList(
        rows = samples.map { sample ->
            LiquidListRow(title = sample.title(l), subtitle = sample.api, showChevron = true, onClick = { select(sample) })
        },
        modifier = Modifier.excludeSwipeBack()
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
internal fun CheckIcon(color: Color) {
    Canvas(Modifier.size(16.dp)) {
        val stroke = 2.2.dp.toPx()
        drawLine(color, Offset(size.width * 0.14f, size.height * 0.54f), Offset(size.width * 0.42f, size.height * 0.82f), stroke, StrokeCap.Round)
        drawLine(color, Offset(size.width * 0.42f, size.height * 0.82f), Offset(size.width * 0.88f, size.height * 0.20f), stroke, StrokeCap.Round)
    }
}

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
