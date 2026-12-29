package io.github.opalusui.playground

import androidx.compose.animation.*
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import io.github.opalusui.opalus.ui.liquid.foundation.*
import io.github.opalusui.opalus.ui.liquid.controls.*
import io.github.opalusui.opalus.ui.surface.SurfaceHost
import io.github.opalusui.playground.resources.Res
import io.github.opalusui.playground.resources.noto_sans_sc_vf
import org.jetbrains.compose.resources.Font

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
    MaterialTheme(colorScheme = colors, typography = typography) {
        LiquidTheme(
            isDark = dark,
            colorScheme = scheme,
            fontFamily = fontFamily,
            renderQuality = quality,
            hapticsPolicy = hapticsPolicy
        ) {
            SurfaceHost {
                BoxWithConstraints(Modifier.fillMaxSize().background(colors.background).safeDrawingPadding().imePadding()) {
                    val split = maxWidth >= 760.dp
                    val current = section ?: if (split) Section.Navigation else null
                    val back = {
                        if (sample != null) sample = null else section = null
                    }
                    val canGoBack = sample != null || (!split && section != null)
                    val currentBack by rememberUpdatedState(back)
                    val swipeOffsetX = remember { Animatable(0f) }
                    val swipeScope = rememberCoroutineScope()
                    backHandler(canGoBack, back)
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
                                    LiquidList(rows = Section.entries.mapIndexed { i, category ->
                                        LiquidListRow(
                                            title = category.title(l),
                                            leading = { SettingsIcon(i) },
                                            showChevron = !split,
                                            trailing = if (split && current == category) {
                                                { Text("✓", color = colors.primary, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
                                            } else null,
                                            onClick = { section = category; sample = null }
                                        )
                                    })
                                } else {
                                    val results = Sample.entries.filter {
                                        it.api.contains(query.trim(), true) || it.title(l).contains(query.trim(), true) ||
                                            it.section.title(l).contains(query.trim(), true)
                                    }
                                    Caption(l("搜索结果", "Results", "検索結果", "검색 결과"))
                                    if (results.isEmpty()) Text(l("没有匹配的组件", "No results", "該当なし", "결과 없음"), color = colors.onSurfaceVariant)
                                    ComponentList(results, l) { section = it.section; sample = it }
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
                        AnimatedContent(
                            targetState = Page(current, sample),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clipToBounds()
                                .pointerInput(canGoBack) {
                                    if (!canGoBack) return@pointerInput
                                    val edgeZonePx = 48.dp.toPx()
                                    val triggerPx = 72.dp.toPx()
                                    awaitEachGesture {
                                        val down = awaitFirstDown(requireUnconsumed = false)
                                        if (down.position.x > edgeZonePx) return@awaitEachGesture
                                        var dragging = false
                                        val dragStart = awaitHorizontalTouchSlopOrCancellation(down.id) { change, over ->
                                            if (over > 0f) {
                                                change.consume()
                                                dragging = true
                                                swipeScope.launch {
                                                    swipeOffsetX.snapTo(over.coerceAtLeast(0f))
                                                }
                                            }
                                        }
                                        if (dragStart == null || !dragging) return@awaitEachGesture
                                        var totalDx = swipeOffsetX.value
                                        val completed = horizontalDrag(dragStart.id) { change ->
                                            val dx = change.positionChange().x
                                            totalDx = (totalDx + dx).coerceAtLeast(0f)
                                            change.consume()
                                            swipeScope.launch { swipeOffsetX.snapTo(totalDx) }
                                        }
                                        if (completed && totalDx >= triggerPx) {
                                            swipeScope.launch { swipeOffsetX.snapTo(0f) }
                                            currentBack()
                                        } else {
                                            swipeScope.launch {
                                                swipeOffsetX.animateTo(0f, spring(dampingRatio = 0.85f, stiffness = 420f))
                                            }
                                        }
                                    }
                                }
                                .graphicsLayer {
                                    translationX = swipeOffsetX.value
                                },
                            transitionSpec = { navigationTransition() },
                            label = "Playground navigation"
                        ) { page ->
                            val category = page.section
                            if (category == null) {
                                settings()
                                return@AnimatedContent
                            }
                            Column(Modifier.fillMaxSize().background(colors.background),
                                horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(Modifier.widthIn(max = 680.dp).fillMaxWidth().height(76.dp).padding(horizontal = 18.dp),
                                    contentAlignment = Alignment.Center) {
                                    if (!split || page.sample != null) {
                                        val description = l("返回", "Back", "戻る", "뒤로")
                                        LiquidIconButton(back, Modifier.align(Alignment.CenterStart).semantics { contentDescription = description }) {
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
                                        ComponentList(Sample.entries.filter { it.section == category }, l) { sample = it }
                                    } else {
                                        Caption(item.api)
                                        Demo(item, l, back)
                                    }
                                    Spacer(Modifier.height(44.dp))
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
private fun ComponentList(samples: List<Sample>, l: Language, select: (Sample) -> Unit) {
    LiquidList(rows = samples.map { sample ->
        LiquidListRow(title = sample.title(l), subtitle = sample.api, showChevron = true, onClick = { select(sample) })
    })
}

@Composable
private fun Caption(text: String) {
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
private fun SettingsIcon(id: Int) {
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
