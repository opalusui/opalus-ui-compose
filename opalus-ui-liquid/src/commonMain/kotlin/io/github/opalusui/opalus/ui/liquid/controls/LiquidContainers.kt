package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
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
 * Row item model for [LiquidList], aligned with SwiftUI `List` / `Form` inset-grouped rows.
 */
@Immutable
data class LiquidListRow(
    val title: String,
    val subtitle: String? = null,
    val valueText: String? = null,
    val showChevron: Boolean = false,
    val destructive: Boolean = false,
    val enabled: Boolean = true,
    val leading: (@Composable () -> Unit)? = null,
    val trailing: (@Composable () -> Unit)? = null,
    val selected: Boolean = false,
    val onClick: (() -> Unit)? = null
)

/**
 * Inset-grouped Liquid Glass list / form section aligned with SwiftUI `List { Section(...) }` on iOS 26/27.
 * Renders optional uppercase header, concentric `22dp → 16dp` interactive rows separated by hairlines,
 * and optional footer caption.
 */
/**
 * Declarative slot overload of [LiquidList] aligned with SwiftUI `List { ... }`.
 * Renders an optional header, a clipped [LiquidGlassSurface] container hosting arbitrary [content] rows,
 * and an optional footer caption.
 */
@Composable
fun LiquidList(
    modifier: Modifier = Modifier,
    header: String? = null,
    footer: String? = null,
    surfaceStyle: LiquidGlassStyle = if (LocalLiquidInSheet.current) LiquidGlassDefaults.identity()
        else LiquidGlassDefaults.solid(isDark = LiquidTheme.isDark),
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    shape: Shape = RoundedRectangle(22.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (header != null) {
            Text(
                text = header,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = scheme.onGlassSecondary.copy(alpha = 0.80f),
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }

        LiquidGlassSurface(
            modifier = Modifier.fillMaxWidth(),
            backdrop = backdrop,
            shape = shape,
            style = surfaceStyle,
            contentColor = scheme.onGlass,
            accessibility = accessibility,
            isolateBackdrop = true
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape),
                content = content
            )
        }

        if (footer != null) {
            Text(
                text = footer,
                fontSize = 12.sp,
                color = scheme.onGlassSecondary.copy(alpha = 0.80f),
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }
    }
}

@Composable
fun LiquidList(
    rows: List<LiquidListRow>,
    modifier: Modifier = Modifier,
    header: String? = null,
    footer: String? = null,
    surfaceStyle: LiquidGlassStyle = if (LocalLiquidInSheet.current) LiquidGlassDefaults.identity()
        else LiquidGlassDefaults.solid(isDark = LiquidTheme.isDark),
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    shape: Shape = RoundedRectangle(22.dp),
    dividerHorizontalPadding: Dp = 18.dp,
    centerRows: Boolean = false,
    innerHeader: (@Composable () -> Unit)? = null
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current
    val haptics = LocalLiquidHapticsController.current
    val dividerColor = if (!isDark) Color.Black.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.12f)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (header != null) {
            Text(
                text = header,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = scheme.onGlassSecondary.copy(alpha = 0.80f),
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }

        LiquidGlassSurface(
            modifier = Modifier.fillMaxWidth(),
            backdrop = backdrop,
            shape = shape,
            style = surfaceStyle,
            contentColor = scheme.onGlass,
            accessibility = accessibility,
            isolateBackdrop = true
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
            ) {
                if (innerHeader != null) {
                    innerHeader()
                    if (rows.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = dividerHorizontalPadding)
                                .height(0.6.dp)
                                .background(dividerColor)
                        )
                    }
                }
                rows.forEachIndexed { index, row ->
                    val titleColor = when {
                        !row.enabled -> scheme.onGlassSecondary.copy(alpha = 0.40f)
                        row.destructive -> scheme.destructive
                        else -> scheme.onGlass
                    }
                    val rowClick = row.onClick
                    val clickable = row.enabled && rowClick != null
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (clickable) {
                                    Modifier
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) {
                                            haptics.perform(
                                                LiquidHapticSource.ListRow,
                                                if (row.destructive) LiquidSensoryFeedback.Warning
                                                else LiquidSensoryFeedback.Selection
                                            )
                                            rowClick.invoke()
                                        }
                                        .liquidInteractivePress(
                                            enabled = true,
                                            physics = LiquidButtonDefaults.physics(),
                                            shape = RectangleShape
                                        )
                                } else {
                                    Modifier
                                }
                            )
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = if (centerRows) {
                            Arrangement.Center
                        } else {
                            Arrangement.spacedBy(12.dp)
                        }
                    ) {
                        if (row.leading != null) {
                            Box(contentAlignment = Alignment.Center) {
                                row.leading.invoke()
                            }
                        }

                        if (centerRows) {
                            Text(
                                text = row.title,
                                fontSize = 15.sp,
                                fontWeight = if (row.destructive) FontWeight.SemiBold else FontWeight.Medium,
                                color = titleColor,
                                textAlign = TextAlign.Center
                            )
                        } else {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = row.title,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = titleColor
                                )
                                if (row.subtitle != null) {
                                    Text(
                                        text = row.subtitle,
                                        fontSize = 12.sp,
                                        color = scheme.onGlassSecondary.copy(alpha = 0.76f)
                                    )
                                }
                            }
                        }

                        if (row.valueText != null) {
                            Text(
                                text = row.valueText,
                                fontSize = 13.sp,
                                color = scheme.onGlassSecondary
                            )
                        }

                        if (row.trailing != null) {
                            Box(contentAlignment = Alignment.Center) {
                                row.trailing.invoke()
                            }
                        }

                        if (row.selected) {
                            val checkColor = if (row.enabled) scheme.accent else titleColor
                            Canvas(modifier = Modifier.size(15.dp)) {
                                val stroke = 2.dp.toPx()
                                drawLine(
                                    color = checkColor,
                                    start = Offset(size.width * 0.14f, size.height * 0.54f),
                                    end = Offset(size.width * 0.42f, size.height * 0.82f),
                                    strokeWidth = stroke,
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = checkColor,
                                    start = Offset(size.width * 0.42f, size.height * 0.82f),
                                    end = Offset(size.width * 0.88f, size.height * 0.20f),
                                    strokeWidth = stroke,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                        if (row.showChevron) {
                            Text(
                                text = "›",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = scheme.onGlassSecondary.copy(alpha = 0.65f)
                            )
                        }
                    }

                    if (index < rows.lastIndex) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = dividerHorizontalPadding)
                                .height(0.6.dp)
                                .background(dividerColor)
                        )
                    }
                }
            }
        }

        if (footer != null) {
            Text(
                text = footer,
                fontSize = 11.sp,
                color = scheme.onGlassSecondary.copy(alpha = 0.72f),
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }
    }
}

/**
 * Expandable Liquid Glass accordion container aligned with SwiftUI `DisclosureGroup` on iOS 26/27.
 * Rotates its disclosure chevron smoothly and reveals nested content inside the same glass surface.
 */
@Composable
fun LiquidDisclosureGroup(
    title: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    surfaceStyle: LiquidGlassStyle = LiquidGlassDefaults.solid(isDark = LiquidTheme.isDark),
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current
    val haptics = LocalLiquidHapticsController.current
    val dividerColor = if (!isDark) Color.Black.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.12f)

    val chevronRotationState = animateFloatAsState(
        targetValue = if (expanded) 90f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 320f),
        label = "LiquidDisclosureChevron"
    )

    LiquidGlassSurface(
        modifier = modifier.fillMaxWidth(),
        backdrop = backdrop,
        shape = RoundedRectangle(20.dp),
        style = surfaceStyle,
        contentColor = scheme.onGlass,
        accessibility = accessibility,
        isolateBackdrop = true
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        haptics.perform(LiquidHapticSource.DisclosureGroup, LiquidSensoryFeedback.Selection)
                        onExpandedChange(!expanded)
                    }
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (leading != null) {
                    Box(contentAlignment = Alignment.Center) { leading() }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onGlass
                    )
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            fontSize = 12.sp,
                            color = scheme.onGlassSecondary.copy(alpha = 0.76f)
                        )
                    }
                }
                Text(
                    text = "›",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.onGlassSecondary,
                    modifier = Modifier.graphicsLayer { rotationZ = chevronRotationState.value }
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(spring(stiffness = 420f)) + expandVertically(
                    animationSpec = spring(dampingRatio = 0.80f, stiffness = 300f)
                ),
                exit = fadeOut(spring(stiffness = 480f)) + shrinkVertically(
                    animationSpec = spring(dampingRatio = 0.90f, stiffness = 380f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(0.6.dp)
                            .background(dividerColor)
                    )
                    content()
                }
            }
        }
    }
}
