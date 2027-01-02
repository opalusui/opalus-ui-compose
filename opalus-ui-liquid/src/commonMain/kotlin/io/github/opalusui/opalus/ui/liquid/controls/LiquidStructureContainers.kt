package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
 * Empty / error / no-results placeholder aligned with SwiftUI `ContentUnavailableView`.
 * Reuses [LiquidGlassSurface] and [LiquidButton].
 */
@Composable
fun LiquidContentUnavailableView(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    icon: (@Composable () -> Unit)? = null,
    actionTitle: String? = null,
    onAction: (() -> Unit)? = null,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    surfaceStyle: LiquidGlassStyle? = null,
    titleContent: (@Composable () -> Unit)? = null,
    descriptionContent: (@Composable () -> Unit)? = null,
    actionContent: (@Composable () -> Unit)? = null
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current

    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (icon != null) {
            LiquidGlassSurface(
                modifier = Modifier.size(62.dp),
                backdrop = backdrop,
                shape = CircleShape,
                style = surfaceStyle ?: LiquidGlassDefaults.regular(isDark = isDark),
                contentColor = scheme.onGlassSecondary,
                accessibility = accessibility
            ) {
                CompositionLocalProvider(LocalContentColor provides scheme.onGlassSecondary) {
                    icon()
                }
            }
        }
        if (titleContent != null) {
            titleContent()
        } else {
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = scheme.onGlass,
                textAlign = TextAlign.Center
            )
        }
        if (descriptionContent != null) {
            descriptionContent()
        } else if (!description.isNullOrEmpty()) {
            Text(
                text = description,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = scheme.onGlassSecondary,
                textAlign = TextAlign.Center
            )
        }
        if (onAction != null && (actionContent != null || actionTitle != null)) {
            LiquidButton(
                onClick = onAction,
                style = LiquidButtonStyle.GlassProminent,
                size = LiquidButtonSize.Small,
                backdrop = backdrop,
                modifier = Modifier.padding(top = 4.dp)
            ) {
                if (actionContent != null) {
                    actionContent()
                } else {
                    Text(actionTitle.orEmpty(), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

/**
 * Built-in search empty-state preset aligned with SwiftUI `ContentUnavailableView.search(text:)`.
 */
@Composable
fun LiquidContentUnavailableSearch(
    query: String = "",
    modifier: Modifier = Modifier,
    title: String? = null,
    description: String? = null,
    actionTitle: String? = null,
    onAction: (() -> Unit)? = null,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    surfaceStyle: LiquidGlassStyle? = null,
    icon: (@Composable () -> Unit)? = { LiquidGlyphSearch(size = 26.dp) },
    titleContent: (@Composable () -> Unit)? = null,
    descriptionContent: (@Composable () -> Unit)? = null,
    actionContent: (@Composable () -> Unit)? = null
) {
    val resolvedTitle = title ?: if (query.isNotBlank()) "No Results for \"$query\"" else "No Results"
    val resolvedDescription = description ?: "Check the spelling or try a new search."
    LiquidContentUnavailableView(
        title = resolvedTitle,
        modifier = modifier,
        description = resolvedDescription,
        icon = icon,
        actionTitle = actionTitle,
        onAction = onAction,
        backdrop = backdrop,
        surfaceStyle = surfaceStyle,
        titleContent = titleContent,
        descriptionContent = descriptionContent,
        actionContent = actionContent
    )
}

/**
 * Grouped content card aligned with SwiftUI `GroupBox`.
 * Reuses [LiquidGlassSurface] with backdrop isolation.
 */
@Composable
fun LiquidGroupBox(
    modifier: Modifier = Modifier,
    title: String? = null,
    icon: (@Composable () -> Unit)? = null,
    cornerRadius: Dp = 22.dp,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    surfaceStyle: LiquidGlassStyle? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current
    val resolvedStyle = surfaceStyle ?: LiquidGlassDefaults.regular(isDark = isDark)

    LiquidGlassSurface(
        modifier = modifier.fillMaxWidth(),
        backdrop = backdrop,
        shape = RoundedRectangle(cornerRadius),
        style = resolvedStyle,
        contentColor = scheme.onGlass,
        accessibility = accessibility,
        contentAlignment = Alignment.TopStart,
        isolateBackdrop = true
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (title != null || icon != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (icon != null) {
                        CompositionLocalProvider(LocalContentColor provides scheme.accent) {
                            Box(modifier = Modifier.size(18.dp), contentAlignment = Alignment.Center) { icon() }
                        }
                    }
                    if (title != null) {
                        Text(
                            text = title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = scheme.onGlass
                        )
                    }
                }
            }
            content()
        }
    }
}

/**
 * Standard key-value form/settings row aligned with SwiftUI `LabeledContent`.
 */
@Composable
fun LiquidLabeledContent(
    label: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    value: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val scheme = LocalLiquidColorScheme.current
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = scheme.onGlass
            )
            if (!subtitle.isNullOrEmpty()) {
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = scheme.onGlassSecondary
                )
            }
        }
        when {
            trailing != null -> trailing()
            value != null -> Text(
                text = value,
                fontSize = 14.sp,
                color = scheme.onGlassSecondary
            )
        }
    }
}

/**
 * Floating capsule page indicator aligned with SwiftUI `.tabViewStyle(.page)` / `UIPageControl`.
 * Reuses [LiquidGlassSurface].
 */
@Composable
fun LiquidPageControl(
    pageCount: Int,
    currentPage: Int,
    onPageSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    surfaceStyle: LiquidGlassStyle? = null
) {
    if (pageCount <= 0) return
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current
    val haptics = LocalLiquidHapticsController.current
    val safePage = currentPage.coerceIn(0, pageCount - 1)

    LiquidGlassSurface(
        modifier = modifier.height(28.dp),
        backdrop = backdrop,
        shape = Capsule(),
        style = surfaceStyle ?: LiquidGlassDefaults.regular(isDark = isDark),
        contentColor = scheme.onGlass,
        accessibility = accessibility
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            repeat(pageCount) { index ->
                val isActive = index == safePage
                val dotWidth by animateDpAsState(
                    targetValue = if (isActive) 18.dp else 7.dp,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = 460f),
                    label = "LiquidPageControlDotWidth"
                )
                val dotColor by animateColorAsState(
                    targetValue = if (isActive) scheme.onGlass else scheme.onGlassSecondary.copy(alpha = 0.36f),
                    animationSpec = tween(durationMillis = 160),
                    label = "LiquidPageControlDotColor"
                )
                Box(
                    modifier = Modifier
                        .width(dotWidth)
                        .height(7.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                        .clickable {
                            if (index != safePage) {
                                haptics.perform(LiquidHapticSource.PageControl, LiquidSensoryFeedback.Selection)
                                onPageSelected(index)
                            }
                        }
                )
            }
        }
    }
}
