package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.Capsule
import com.kyant.shapes.RoundedRectangle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassStyle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassSurface
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidSensoryFeedback
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidBackdrop
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidColorScheme
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidHapticSource
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidHapticsController

/**
 * Navigation item descriptor for [LiquidSidebar] / [LiquidNavigationSplitView].
 */
@Immutable
data class LiquidSidebarItem(
    val id: String,
    val title: String,
    val section: String? = null,
    val badge: String? = null,
    val icon: (@Composable () -> Unit)? = null
)

/**
 * Floating iOS 26 / macOS 26 Liquid Glass sidebar aligned with SwiftUI `NavigationSplitView` sidebar.
 * Reuses [LiquidGlassSurface] and [LiquidBadge].
 */
@Composable
fun LiquidSidebar(
    items: List<LiquidSidebarItem>,
    selectedId: String,
    onSelect: (LiquidSidebarItem) -> Unit,
    modifier: Modifier = Modifier,
    header: (@Composable ColumnScope.() -> Unit)? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    width: Dp = 228.dp,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    surfaceStyle: LiquidGlassStyle? = null
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current
    val haptics = LocalLiquidHapticsController.current
    val resolvedStyle = surfaceStyle ?: LiquidGlassDefaults.frosted(isDark = isDark)

    LiquidGlassSurface(
        modifier = modifier.width(width),
        backdrop = backdrop,
        shape = RoundedRectangle(26.dp),
        style = resolvedStyle,
        contentColor = scheme.onGlass,
        accessibility = accessibility,
        contentAlignment = Alignment.TopStart,
        isolateBackdrop = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (header != null) {
                header()
                Spacer(Modifier.height(6.dp))
            }

            var lastSection: String? = null
            items.forEach { item ->
                if (item.section != null && item.section != lastSection) {
                    if (lastSection != null) Spacer(Modifier.height(6.dp))
                    Text(
                        text = item.section.uppercase(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onGlassSecondary.copy(alpha = 0.72f),
                        letterSpacing = 0.6.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                    lastSection = item.section
                }

                val isSelected = item.id == selectedId
                val bgColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        if (!isDark) scheme.accent.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.16f)
                    } else {
                        Color.Transparent
                    },
                    animationSpec = tween(durationMillis = 160),
                    label = "LiquidSidebarItemBg"
                )
                val fgColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        if (!isDark) scheme.accent else Color.White
                    } else {
                        scheme.onGlass
                    },
                    animationSpec = tween(durationMillis = 160),
                    label = "LiquidSidebarItemFg"
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(Capsule())
                        .background(bgColor)
                        .clickable {
                            haptics.perform(LiquidHapticSource.ListRow, LiquidSensoryFeedback.Selection)
                            onSelect(item)
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CompositionLocalProvider(LocalContentColor provides fgColor) {
                        if (item.icon != null) {
                            Box(modifier = Modifier.size(22.dp), contentAlignment = Alignment.Center) {
                                ProvideTextStyle(TextStyle(fontSize = 17.sp, lineHeight = 20.sp), item.icon)
                            }
                        }
                        Text(
                            text = item.title,
                            fontSize = 16.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = fgColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (!item.badge.isNullOrEmpty()) {
                        LiquidBadge(
                            text = item.badge,
                            tint = if (isSelected) scheme.accent else scheme.onGlassSecondary.copy(alpha = 0.25f)
                        )
                    }
                }
            }

            if (footer != null) {
                Spacer(Modifier.height(8.dp))
                footer()
            }
        }
    }
}

/**
 * Two-pane iOS 26 / macOS 26 split view aligned with SwiftUI `NavigationSplitView`.
 * Reuses [LiquidSidebar] and [LiquidIconButton] for the collapsible sidebar toggle.
 */
/**
 * Declarative slot overload of [LiquidNavigationSplitView] aligned with SwiftUI `NavigationSplitView(sidebar:detail:)`.
 */
@Composable
fun LiquidNavigationSplitView(
    sidebar: @Composable (closeSidebar: () -> Unit) -> Unit,
    modifier: Modifier = Modifier,
    sidebarWidth: Dp = 216.dp,
    initialSidebarVisible: Boolean? = null,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    detail: @Composable (toggleSidebar: () -> Unit, isSidebarVisible: Boolean) -> Unit
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val compact = maxWidth < 460.dp
        val availableWidth = (maxWidth - 52.dp).coerceAtLeast(0.dp)
        var sidebarVisible by remember(compact) { mutableStateOf(initialSidebarVisible ?: !compact) }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            AnimatedVisibility(
                visible = sidebarVisible,
                enter = expandHorizontally(spring(dampingRatio = 0.86f, stiffness = 360f)) + fadeIn(),
                exit = shrinkHorizontally(spring(dampingRatio = 0.92f, stiffness = 420f)) + fadeOut()
            ) {
                Box(modifier = Modifier.width(sidebarWidth.coerceAtMost(availableWidth))) {
                    sidebar { if (compact) sidebarVisible = false }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LiquidIconButton(
                    onClick = { sidebarVisible = !sidebarVisible },
                    style = LiquidButtonStyle.Glass,
                    size = 36.dp,
                    backdrop = backdrop
                ) {
                    LiquidGlyphSidebar(size = 18.dp)
                }
                if (!compact || !sidebarVisible) {
                    detail({ sidebarVisible = !sidebarVisible }, sidebarVisible)
                }
            }
        }
    }
}

@Composable
fun LiquidNavigationSplitView(
    sidebarItems: List<LiquidSidebarItem>,
    selectedId: String,
    onSelect: (LiquidSidebarItem) -> Unit,
    modifier: Modifier = Modifier,
    sidebarHeader: (@Composable ColumnScope.() -> Unit)? = null,
    sidebarFooter: (@Composable ColumnScope.() -> Unit)? = null,
    sidebarWidth: Dp = 216.dp,
    initialSidebarVisible: Boolean? = null,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    surfaceStyle: LiquidGlassStyle? = null,
    detail: @Composable (toggleSidebar: () -> Unit, isSidebarVisible: Boolean) -> Unit
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val compact = maxWidth < 460.dp
        val availableWidth = (maxWidth - 52.dp).coerceAtLeast(0.dp)
        var sidebarVisible by remember(compact) { mutableStateOf(initialSidebarVisible ?: !compact) }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            AnimatedVisibility(
                visible = sidebarVisible,
                enter = expandHorizontally(spring(dampingRatio = 0.86f, stiffness = 360f)) + fadeIn(),
                exit = shrinkHorizontally(spring(dampingRatio = 0.92f, stiffness = 420f)) + fadeOut()
            ) {
                LiquidSidebar(
                    items = sidebarItems,
                    selectedId = selectedId,
                    onSelect = { item ->
                        onSelect(item)
                        if (compact) sidebarVisible = false
                    },
                    header = sidebarHeader,
                    footer = sidebarFooter,
                    width = sidebarWidth.coerceAtMost(availableWidth),
                    backdrop = backdrop,
                    surfaceStyle = surfaceStyle
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LiquidIconButton(
                    onClick = { sidebarVisible = !sidebarVisible },
                    style = LiquidButtonStyle.Glass,
                    size = 36.dp,
                    backdrop = backdrop
                ) {
                    LiquidGlyphSidebar(size = 18.dp)
                }
                if (!compact || !sidebarVisible) {
                    detail({ sidebarVisible = !sidebarVisible }, sidebarVisible)
                }
            }
        }
    }
}
