package io.github.opalusui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.ui.semantics.Role
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidRenderQuality
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidRenderQuality
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.opalusui.i18n.DocsLanguage
import io.github.opalusui.i18n.LocalDocsLanguage
import io.github.opalusui.i18n.l10n
import io.github.opalusui.i18n.localizedBadge
import io.github.opalusui.i18n.localizedTitle
import io.github.opalusui.opalus.ui.liquid.controls.LocalLiquidPopoverDismissSignal
import io.github.opalusui.opalus.ui.surface.SurfaceHost
import io.github.opalusui.opalus.ui.surface.useSurface
import io.github.opalusui.stories.LiquidBadgeChipStoryPage
import io.github.opalusui.stories.LiquidBarsStoryPage
import io.github.opalusui.stories.LiquidButtonStoryPage
import io.github.opalusui.stories.LiquidContainersStoryPage
import io.github.opalusui.stories.LiquidControlGroupStoryPage
import io.github.opalusui.stories.LiquidGaugeStoryPage
import io.github.opalusui.stories.LiquidGlassSurfaceStoryPage
import io.github.opalusui.stories.LiquidHapticsStoryPage
import io.github.opalusui.stories.LiquidIconButtonStoryPage
import io.github.opalusui.stories.LiquidLayoutEffectsStoryPage
import io.github.opalusui.stories.LiquidMenuStoryPage
import io.github.opalusui.stories.LiquidOverlaysStoryPage
import io.github.opalusui.stories.LiquidProgressViewStoryPage
import io.github.opalusui.stories.LiquidSearchBarStoryPage
import io.github.opalusui.stories.LiquidSegmentedControlStoryPage
import io.github.opalusui.stories.LiquidSliderStoryPage
import io.github.opalusui.stories.LiquidDataAndFeedbackSuiteStoryPage
import io.github.opalusui.stories.LiquidNavigationSuiteStoryPage
import io.github.opalusui.stories.LiquidPickersAndEditorStoryPage
import io.github.opalusui.stories.LiquidStepperStoryPage
import io.github.opalusui.stories.LiquidTextFieldStoryPage
import io.github.opalusui.stories.LiquidThemeStoryPage
import io.github.opalusui.stories.LiquidToggleStoryPage
import kotlinx.coroutines.launch

enum class NavSection(val title: String) {
    GETTING_STARTED("GETTING STARTED"),
    FOUNDATION("FOUNDATION · PHASE 0"),
    ACTIONS("ACTIONS & BUTTONS"),
    INPUTS("SELECTION & INPUTS"),
    FEEDBACK("SEARCH, FEEDBACK & MENUS"),
    BARS_OVERLAYS("BARS, OVERLAYS & LISTS"),
    NAVIGATION_CORE("NAVIGATION & CORE")
}

enum class NavDestination(val title: String, val badge: String, val section: NavSection) {
    OVERVIEW("Overview", "Start", NavSection.GETTING_STARTED),
    CONTROLS("All Controls Playground", "Live", NavSection.GETTING_STARTED),
    INSTALLATION("Installation", "v0.3.10", NavSection.GETTING_STARTED),

    STORY_THEME("LiquidTheme & Backdrop", "Theme", NavSection.FOUNDATION),
    STORY_HAPTICS("Native Haptics", "Taptic", NavSection.FOUNDATION),
    STORY_GLASS_SURFACE("LiquidGlassSurface", "Material", NavSection.FOUNDATION),
    STORY_LAYOUT_EFFECTS("Concentric & ScrollEdge", "Layout", NavSection.FOUNDATION),

    STORY_BUTTON("LiquidButton", "SwiftUI", NavSection.ACTIONS),
    STORY_ICON_BUTTON("LiquidIconButton", "Orb", NavSection.ACTIONS),
    STORY_CONTROL_GROUP("LiquidControlGroup", "Cluster", NavSection.ACTIONS),

    STORY_TOGGLE("LiquidToggle", "Switch", NavSection.INPUTS),
    STORY_SLIDER("LiquidSlider", "Slider", NavSection.INPUTS),
    STORY_SEGMENTED("LiquidSegmentedControl", "Picker", NavSection.INPUTS),
    STORY_STEPPER("LiquidStepper", "Stepper", NavSection.INPUTS),
    STORY_TEXT_FIELD("LiquidTextField & Secure", "Input", NavSection.INPUTS),

    STORY_SEARCH_BAR("LiquidSearchBar", "Search", NavSection.FEEDBACK),
    STORY_PROGRESS("LiquidProgressView", "Progress", NavSection.FEEDBACK),
    STORY_GAUGE("LiquidGauge", "Gauge", NavSection.FEEDBACK),
    STORY_BADGE_CHIP("LiquidBadge & Chip", "Tags", NavSection.FEEDBACK),
    STORY_MENU("LiquidMenu", "Menu", NavSection.FEEDBACK),

    STORY_BARS("NavBar & Toolbar", "Bars", NavSection.BARS_OVERLAYS),
    STORY_OVERLAYS("Sheet, Alert & Dialog", "Overlays", NavSection.BARS_OVERLAYS),
    STORY_CONTAINERS("List & Disclosure", "Lists", NavSection.BARS_OVERLAYS),
    STORY_PICKERS_POPOVERS("Pickers & Popover", "P0", NavSection.BARS_OVERLAYS),
    STORY_NAV_STRUCTURE("Sidebar & Structure", "P1", NavSection.BARS_OVERLAYS),
    STORY_DATA_EXTRAS("Table, Inspector & Tips", "P2", NavSection.BARS_OVERLAYS),

    LIQUID("Liquid Tab Bar", "HIG 27", NavSection.NAVIGATION_CORE),
    METABALL("Liquid Metaball", "iOS 27", NavSection.NAVIGATION_CORE),
    DIALOGS("M3 Dialogs (SurfaceHost)", "Core", NavSection.NAVIGATION_CORE)
}

@Composable
fun App() {
    var isDarkTheme by remember { mutableStateOf(true) }
    var currentLanguage by remember { mutableStateOf(DocsLanguage.ZH) }
    var quality by remember { mutableStateOf(LiquidRenderQuality.Liquid) }
    var currentNav by remember { mutableStateOf(NavDestination.OVERVIEW) }

    // Material You (Material 3) Tonal Color Schemes
    val colorScheme = if (isDarkTheme) {
        darkColorScheme(
            primary = Color(0xFF9ECAFF),
            onPrimary = Color(0xFF003258),
            primaryContainer = Color(0xFF00497D),
            onPrimaryContainer = Color(0xFFD1E4FF),
            secondary = Color(0xFFBBC7DB),
            onSecondary = Color(0xFF253140),
            secondaryContainer = Color(0xFF3B4858),
            onSecondaryContainer = Color(0xFFD7E3F7),
            tertiary = Color(0xFFD7BEE4),
            onTertiary = Color(0xFF3B2948),
            tertiaryContainer = Color(0xFF523F5F),
            onTertiaryContainer = Color(0xFFF3DAFF),
            background = Color(0xFF111318),
            onBackground = Color(0xFFE2E2E9),
            surface = Color(0xFF191C20),
            onSurface = Color(0xFFC6C6CD),
            surfaceVariant = Color(0xFF282A2F),
            onSurfaceVariant = Color(0xFF8E9099)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF0061A4),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFD1E4FF),
            onPrimaryContainer = Color(0xFF001D36),
            secondary = Color(0xFF535F70),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFD7E3F7),
            onSecondaryContainer = Color(0xFF101C2B),
            tertiary = Color(0xFF6B5778),
            onTertiary = Color(0xFFFFFFFF),
            tertiaryContainer = Color(0xFFF3DAFF),
            onTertiaryContainer = Color(0xFF251432),
            background = Color(0xFFFDFBFF),
            onBackground = Color(0xFF1A1C1E),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF1A1C1E),
            surfaceVariant = Color(0xFFECEFF5),
            onSurfaceVariant = Color(0xFF44474F)
        )
    }

    CompositionLocalProvider(
        LocalDocsLanguage provides currentLanguage,
        LocalLiquidRenderQuality provides quality
    ) {
        MaterialTheme(colorScheme = colorScheme) {
            SurfaceHost {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val isMobile = maxWidth < 840.dp
                    val scope = rememberCoroutineScope()
                    val drawerState = rememberDrawerState(DrawerValue.Closed)
                    val surfaceController = useSurface()
                    var overlayDismissSignal by remember { mutableIntStateOf(0) }

                    LaunchedEffect(drawerState.targetValue, currentNav) {
                        if (drawerState.targetValue == DrawerValue.Open) {
                            overlayDismissSignal++
                            surfaceController.hideAll()
                        }
                    }
                    LaunchedEffect(currentNav) {
                        overlayDismissSignal++
                        surfaceController.hideAll()
                    }

                    val contentComposable: @Composable () -> Unit = {
                        SelectionContainer {
                            when (currentNav) {
                                NavDestination.OVERVIEW -> OverviewPage(
                                    onNavigateToLiquid = { currentNav = NavDestination.LIQUID },
                                    onNavigateToMetaball = { currentNav = NavDestination.METABALL },
                                    onNavigateToDialogs = { currentNav = NavDestination.DIALOGS },
                                    onNavigateToControls = { currentNav = NavDestination.CONTROLS },
                                    onNavigateToHaptics = { currentNav = NavDestination.STORY_HAPTICS }
                                )
                                NavDestination.CONTROLS -> LiquidControlsDemoPage(isDarkTheme = isDarkTheme)
                                NavDestination.STORY_THEME -> LiquidThemeStoryPage(isDarkTheme = isDarkTheme)
                                NavDestination.STORY_HAPTICS -> LiquidHapticsStoryPage(isDarkTheme = isDarkTheme)
                                NavDestination.STORY_GLASS_SURFACE -> LiquidGlassSurfaceStoryPage(isDarkTheme = isDarkTheme)
                                NavDestination.STORY_LAYOUT_EFFECTS -> LiquidLayoutEffectsStoryPage(isDarkTheme = isDarkTheme)
                                NavDestination.STORY_BUTTON -> LiquidButtonStoryPage(isDarkTheme = isDarkTheme)
                                NavDestination.STORY_ICON_BUTTON -> LiquidIconButtonStoryPage(isDarkTheme = isDarkTheme)
                                NavDestination.STORY_CONTROL_GROUP -> LiquidControlGroupStoryPage(isDarkTheme = isDarkTheme)
                                NavDestination.STORY_TOGGLE -> LiquidToggleStoryPage(isDarkTheme = isDarkTheme)
                                NavDestination.STORY_SLIDER -> LiquidSliderStoryPage(isDarkTheme = isDarkTheme)
                                NavDestination.STORY_SEGMENTED -> LiquidSegmentedControlStoryPage(isDarkTheme = isDarkTheme)
                                NavDestination.STORY_STEPPER -> LiquidStepperStoryPage(isDarkTheme = isDarkTheme)
                                NavDestination.STORY_TEXT_FIELD -> LiquidTextFieldStoryPage(isDarkTheme = isDarkTheme)
                                NavDestination.STORY_SEARCH_BAR -> LiquidSearchBarStoryPage(isDarkTheme = isDarkTheme)
                                NavDestination.STORY_PROGRESS -> LiquidProgressViewStoryPage(isDarkTheme = isDarkTheme)
                                NavDestination.STORY_GAUGE -> LiquidGaugeStoryPage(isDarkTheme = isDarkTheme)
                                NavDestination.STORY_BADGE_CHIP -> LiquidBadgeChipStoryPage(isDarkTheme = isDarkTheme)
                                NavDestination.STORY_MENU -> LiquidMenuStoryPage(isDarkTheme = isDarkTheme)
                                NavDestination.STORY_BARS -> LiquidBarsStoryPage(isDarkTheme = isDarkTheme)
                                NavDestination.STORY_OVERLAYS -> LiquidOverlaysStoryPage(isDarkTheme = isDarkTheme)
                                NavDestination.STORY_CONTAINERS -> LiquidContainersStoryPage(isDarkTheme = isDarkTheme)
                                NavDestination.STORY_PICKERS_POPOVERS -> LiquidPickersAndEditorStoryPage(isDarkTheme = isDarkTheme)
                                NavDestination.STORY_NAV_STRUCTURE -> LiquidNavigationSuiteStoryPage(isDarkTheme = isDarkTheme)
                                NavDestination.STORY_DATA_EXTRAS -> LiquidDataAndFeedbackSuiteStoryPage(isDarkTheme = isDarkTheme)
                                NavDestination.LIQUID -> LiquidDemoPage(isDarkTheme = isDarkTheme)
                                NavDestination.METABALL -> LiquidMetaballDemoPage(isDarkTheme = isDarkTheme)
                                NavDestination.DIALOGS -> DialogsDemoPage()
                                NavDestination.INSTALLATION -> InstallationPage()
                            }
                        }
                    }

                    LaunchedEffect(isMobile) {
                        if (!isMobile && drawerState.isOpen) {
                            drawerState.close()
                        }
                    }

                    ModalNavigationDrawer(
                        drawerState = drawerState,
                        gesturesEnabled = isMobile,
                        drawerContent = {
                            if (isMobile) {
                                ModalDrawerSheet(
                                    modifier = Modifier.widthIn(max = 300.dp).fillMaxHeight(),
                                    drawerContainerColor = MaterialTheme.colorScheme.surface
                                ) {
                                    M3SidebarContent(
                                        currentNav = currentNav,
                                        onSelectNav = {
                                            currentNav = it
                                            scope.launch { drawerState.close() }
                                        },
                                        currentLanguage = currentLanguage,
                                        onSelectLanguage = { currentLanguage = it },
                                        onClose = { scope.launch { drawerState.close() } },
                                        isDrawer = true,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            M3TopAppBar(
                                isDarkTheme = isDarkTheme,
                                onToggleTheme = { isDarkTheme = !isDarkTheme },
                                currentLanguage = currentLanguage,
                                onSelectLanguage = { currentLanguage = it },
                                isMobile = isMobile,
                                onOpenDrawer = {
                                    if (isMobile) {
                                        scope.launch { drawerState.open() }
                                    }
                                }
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            ) {
                                if (!isMobile) {
                                    M3SidebarContent(
                                        currentNav = currentNav,
                                        onSelectNav = { currentNav = it },
                                        currentLanguage = currentLanguage,
                                        onSelectLanguage = { currentLanguage = it },
                                        modifier = Modifier
                                            .width(280.dp)
                                            .fillMaxHeight()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .width(1.dp)
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                    )
                                }
                                Column(Modifier.weight(1f).fillMaxHeight()) {
                                    LiquidQualitySelector(quality, onSelect = { quality = it })
                                    CompositionLocalProvider(LocalLiquidPopoverDismissSignal provides overlayDismissSignal) {
                                        contentComposable()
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
}

@Composable
private fun LiquidQualitySelector(quality: LiquidRenderQuality, onSelect: (LiquidRenderQuality) -> Unit) {
    val colors = MaterialTheme.colorScheme
    var showMetrics by remember { mutableStateOf(false) }
    var switchedAt by remember { mutableStateOf<String?>(null) }
    Row(
        modifier = Modifier.fillMaxWidth().background(colors.surface).padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = l10n(en = "Quality", zh = "画质", ja = "画質", ko = "화질"),
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant
        )
        Spacer(Modifier.width(10.dp))
        Row(
            Modifier.weight(1f, fill = false).widthIn(max = 324.dp).fillMaxWidth().selectableGroup()
                .clip(RoundedCornerShape(20.dp)).background(colors.surfaceVariant).padding(3.dp)
        ) {
            LiquidRenderQuality.entries.forEach { tier ->
                val selected = quality == tier
                Box(
                    modifier = Modifier.weight(1f).height(34.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (selected) colors.primary else Color.Transparent)
                        .selectable(selected, role = Role.RadioButton) {
                            if (!selected) {
                                switchedAt = kotlin.time.Clock.System.now().toString().substringAfter('T').take(8)
                                onSelect(tier)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when (tier) {
                            LiquidRenderQuality.Liquid -> l10n(en = "Liquid", zh = "液态", ja = "リキッド", ko = "리퀴드")
                            LiquidRenderQuality.Frosted -> l10n(en = "Frosted", zh = "磨砂", ja = "すりガラス", ko = "반투명")
                            LiquidRenderQuality.Solid -> l10n(en = "Solid", zh = "纯色", ja = "単色", ko = "단색")
                        },
                        color = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }
            }
        }
        Text(
            text = if (showMetrics) "FPS ▴" else "FPS ▾",
            modifier = Modifier.clip(RoundedCornerShape(16.dp)).clickable { showMetrics = !showMetrics }
                .padding(horizontal = 10.dp, vertical = 9.dp),
            color = if (showMetrics) colors.primary else colors.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium
        )
    }
    if (showMetrics) LiquidFramePanel(quality, switchedAt)
}

@Composable
private fun M3LanguageSelector(
    currentLanguage: DocsLanguage,
    onSelectLanguage: (DocsLanguage) -> Unit,
    compact: Boolean
) {
    if (compact) {
        var expanded by remember { mutableStateOf(false) }
        Box {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { expanded = true }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "${currentLanguage.shortLabel} ▾",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                DocsLanguage.entries.forEach { lang ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "${lang.shortLabel} · ${lang.nativeName}",
                                fontWeight = if (lang == currentLanguage) FontWeight.Bold else FontWeight.Normal,
                                color = if (lang == currentLanguage) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        },
                        onClick = {
                            onSelectLanguage(lang)
                            expanded = false
                        }
                    )
                }
            }
        }
    } else {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DocsLanguage.entries.forEach { lang ->
                val selected = lang == currentLanguage
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(
                            if (selected) MaterialTheme.colorScheme.primaryContainer
                            else Color.Transparent
                        )
                        .clickable { onSelectLanguage(lang) }
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = lang.shortLabel,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun M3MenuIcon(
    tint: Color,
    modifier: Modifier = Modifier.size(24.dp)
) {
    Canvas(modifier = modifier) {
        val stroke = 2.dp.toPx()
        val w = size.width
        val h = size.height
        val startX = w * 0.15f
        val endX = w * 0.85f
        drawLine(tint, Offset(startX, h * 0.28f), Offset(endX, h * 0.28f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(tint, Offset(startX, h * 0.50f), Offset(endX, h * 0.50f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(tint, Offset(startX, h * 0.72f), Offset(endX, h * 0.72f), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}

@Composable
private fun M3CloseIcon(
    tint: Color,
    modifier: Modifier = Modifier.size(20.dp)
) {
    Canvas(modifier = modifier) {
        val stroke = 2.dp.toPx()
        val w = size.width
        val h = size.height
        val inset = w * 0.22f
        val end = w * 0.78f
        drawLine(tint, Offset(inset, inset), Offset(end, end), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(tint, Offset(inset, end), Offset(end, inset), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}

@Composable
private fun M3TopAppBar(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    currentLanguage: DocsLanguage,
    onSelectLanguage: (DocsLanguage) -> Unit,
    isMobile: Boolean,
    onOpenDrawer: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = if (isMobile) 16.dp else 24.dp, vertical = if (isMobile) 10.dp else 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: [Drawer Button if mobile] + Title & Badge
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isMobile) {
                IconButton(onClick = onOpenDrawer) {
                    M3MenuIcon(tint = MaterialTheme.colorScheme.onSurface)
                }
                Spacer(modifier = Modifier.width(4.dp))
            }

            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Opalus UI",
                        style = if (isMobile) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface,
                        letterSpacing = (-0.5).sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    M3Badge("v0.3.10", isPrimary = true)
                }
                if (!isMobile) {
                    Text(
                        text = l10n(
                            en = "Material You Design System & HIG Fluid Glass Components",
                            zh = "Material You 设计系统 & Apple HIG 流体玻璃跨平台组件库",
                            ja = "Material You デザインシステム & HIG 流体ガラスコンポーネント",
                            ko = "Material You 디자인 시스템 & HIG 리퀴드 글래스 컴포넌트"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Right: Language Switcher + Badges (if desktop) + Theme Switch
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (!isMobile) {
                M3Badge("Android")
                Spacer(modifier = Modifier.width(6.dp))
                M3Badge("Desktop JVM")
                Spacer(modifier = Modifier.width(6.dp))
                M3Badge("iOS")
                Spacer(modifier = Modifier.width(6.dp))
                M3Badge("Web Wasm")
                Spacer(modifier = Modifier.width(12.dp))
            }

            M3LanguageSelector(
                currentLanguage = currentLanguage,
                onSelectLanguage = onSelectLanguage,
                compact = isMobile
            )
            Spacer(modifier = Modifier.width(if (isMobile) 8.dp else 12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!isMobile) {
                    Text(
                        text = if (isDarkTheme) {
                            l10n("Dark", "深色", "ダーク", "다크")
                        } else {
                            l10n("Light", "浅色", "ライト", "라이트")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Switch(
                    checked = isDarkTheme,
                    onCheckedChange = { onToggleTheme() }
                )
            }
        }
    }
}

@Composable
private fun M3SidebarContent(
    currentNav: NavDestination,
    onSelectNav: (NavDestination) -> Unit,
    currentLanguage: DocsLanguage,
    onSelectLanguage: (DocsLanguage) -> Unit,
    onClose: (() -> Unit)? = null,
    isDrawer: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        if (isDrawer && onClose != null) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Opalus UI",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    M3Badge("v0.3.10", isPrimary = true)
                }
                IconButton(onClick = onClose) {
                    M3CloseIcon(tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Box(modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)) {
                M3LanguageSelector(
                    currentLanguage = currentLanguage,
                    onSelectLanguage = onSelectLanguage,
                    compact = false
                )
            }
        }

        NavSection.entries.forEachIndexed { sectionIndex, section ->
            if (sectionIndex > 0) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .height(0.8.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Text(
                text = section.localizedTitle(currentLanguage),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                letterSpacing = 1.sp,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )

            NavDestination.entries
                .filter { it.section == section }
                .forEach { dest ->
                    val isSelected = dest == currentNav
                    val pillBg = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        Color.Transparent
                    }
                    val textCol = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(pillBg)
                            .clickable { onSelectNav(dest) }
                            .padding(horizontal = 14.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = dest.localizedTitle(currentLanguage),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = textCol
                        )

                        M3Badge(text = dest.localizedBadge(currentLanguage), isPrimary = isSelected)
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (isDrawer) {
            Text(
                text = l10n("PLATFORMS", "支持平台", "対応プラットフォーム", "지원 플랫폼"),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                letterSpacing = 1.sp,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                M3Badge("Android")
                M3Badge("JVM")
                M3Badge("iOS")
                M3Badge("Wasm")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = l10n("ABOUT OPALUS", "关于 OPALUS", "OPALUS について", "OPALUS 소개"),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            letterSpacing = 1.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )

        Text(
            text = l10n(
                en = "Designed for seamless multiplatform deployment. Open source under Apache 2.0 license.",
                zh = "专为无缝跨平台部署而设计，基于 Apache 2.0 协议开源。",
                ja = "シームレスなマルチプラットフォーム展開のために設計。Apache 2.0 ライセンスで公開。",
                ko = "원활한 멀티플랫폼 배포를 위해 설계되었으며 Apache 2.0 라이선스로 오픈소스 공개됩니다."
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp),
            lineHeight = 18.sp
        )
    }
}
