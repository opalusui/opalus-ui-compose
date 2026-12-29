package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.Capsule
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

internal fun formatBadgeCount(count: Int, maxCount: Int = 99): String = when {
    count <= 0 -> ""
    count > maxCount -> "$maxCount+"
    else -> count.toString()
}

/**
 * Compact SwiftUI `.badge(...)` capsule pill or dot indicator with automatic contrast text
 * for any arbitrary RGB `tint`.
 */
@Composable
fun LiquidBadge(
    count: Int? = null,
    text: String? = null,
    modifier: Modifier = Modifier,
    maxCount: Int = 99,
    tint: Color = LocalLiquidColorScheme.current.destructive
) {
    val label = text ?: count?.let { formatBadgeCount(it, maxCount) }
    val contentColor = if (tint.luminance() > 0.62f) Color.Black.copy(alpha = 0.88f) else Color.White

    if (label.isNullOrEmpty()) {
        Box(
            modifier = modifier
                .size(10.dp)
                .background(color = tint, shape = CircleShape)
        )
    } else {
        Box(
            modifier = modifier
                .defaultMinSize(minWidth = 20.dp, minHeight = 20.dp)
                .background(color = tint, shape = Capsule())
                .padding(horizontal = 6.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                lineHeight = 13.sp
            )
        }
    }
}

/**
 * Interactive Liquid Glass filter/tag chip aligned with iOS 26 floating pills.
 * Supports selection state, arbitrary RGB `tint`, leading/trailing slots, and fluid press swell.
 */
@Composable
fun LiquidChip(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = Color.Unspecified,
    surfaceStyle: LiquidGlassStyle? = null,
    shape: Shape = Capsule(),
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    physics: LiquidButtonPhysics = LiquidButtonDefaults.physics(pressedScale = 1.035f, maxPullOffsetDp = 1.5f),
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    label: @Composable RowScope.() -> Unit
) {
    val isDark = LiquidTheme.isDark
    val accessibility = LocalLiquidAccessibility.current
    val haptics = LocalLiquidHapticsController.current
    val resolvedTint = if (tint != Color.Unspecified) tint else LocalLiquidColorScheme.current.accent
    val pressState = rememberLiquidPressState()
    val interactionSource = remember { MutableInteractionSource() }

    val glassStyle = if (surfaceStyle != null && !selected) {
        surfaceStyle
    } else if (selected) {
        LiquidGlassDefaults.prominent(
            isDark = isDark,
            accentColor = resolvedTint,
            interactive = true
        )
    } else {
        LiquidGlassDefaults.regular(
            isDark = isDark,
            tint = if (tint != Color.Unspecified) tint.copy(alpha = if (!isDark) 0.12f else 0.18f) else Color.Unspecified,
            interactive = true,
            borderColor = LocalLiquidColorScheme.current.glassBorder
        )
    }

    val contentColor = if (selected) {
        if (resolvedTint.luminance() > 0.62f) Color.Black.copy(alpha = 0.88f) else Color.White
    } else if (tint != Color.Unspecified) {
        if (!isDark) {
            if (tint.luminance() > 0.62f) lerpColor(tint, Color.Black, 0.36f) else tint
        } else {
            lerpColor(tint, Color.White, 0.24f)
        }
    } else {
        LocalLiquidColorScheme.current.onGlass
    }

    LiquidGlassSurface(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.45f)
            .liquidPressTracker(
                pressState = pressState,
                enabled = enabled,
                physics = physics,
                applyTransform = false
            )
            .clickable(
                enabled = enabled,
                role = Role.Checkbox,
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptics.perform(LiquidHapticSource.Chip, LiquidSensoryFeedback.Selection)
                    onClick()
                }
            )
            .defaultMinSize(minHeight = 34.dp),
        backdrop = backdrop,
        shape = shape,
        style = glassStyle,
        contentColor = contentColor,
        accessibility = accessibility,
        scaleObserver = {
            pressState.progress
            pressState.pullXAnim.value
            pressState.pullYAnim.value
        },
        onMetaballManagedChanged = { pressState.isMetaballManaged = it },
        surfaceModifier = Modifier
            .liquidPressTransform(pressState, physics)
            .liquidPressSheenOverlay(
                pressState = pressState,
                physics = physics,
                shape = shape
            ),
        overlayModifier = Modifier
    ) {
        Row(
            modifier = Modifier
                .liquidSmoothPressTransform(
                    pressState = pressState,
                    physics = physics
                )
                .padding(horizontal = 13.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                leadingContent?.invoke()
                label()
                trailingContent?.invoke()
            }
        }
    }
}
