package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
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

@Immutable
data class LiquidControlGroupDimensions(
    val height: Dp = 44.dp,
    val horizontalPadding: Dp = 0.dp,
    val itemHorizontalPadding: Dp = 14.dp,
    val itemSpacing: Dp = 0.dp,
    val dividerHeight: Dp = 20.dp,
    val dividerThickness: Dp = 0.6.dp
)

object LiquidControlGroupDefaults {
    fun dimensions(
        height: Dp = 44.dp,
        horizontalPadding: Dp = 0.dp,
        itemHorizontalPadding: Dp = 14.dp,
        itemSpacing: Dp = 0.dp,
        dividerHeight: Dp = 20.dp,
        dividerThickness: Dp = 0.6.dp
    ): LiquidControlGroupDimensions = LiquidControlGroupDimensions(
        height = height,
        horizontalPadding = horizontalPadding,
        itemHorizontalPadding = itemHorizontalPadding,
        itemSpacing = itemSpacing,
        dividerHeight = dividerHeight,
        dividerThickness = dividerThickness
    )
}

interface LiquidControlGroupScope {
    @Composable
    fun Item(
        onClick: () -> Unit,
        enabled: Boolean = true,
        modifier: Modifier = Modifier,
        content: @Composable RowScope.() -> Unit
    )

    @Composable
    fun Divider()
}

private class LiquidControlGroupScopeImpl(
    private val dimensions: LiquidControlGroupDimensions,
    private val contentColor: Color,
    private val dividerColor: Color,
    private val physics: LiquidButtonPhysics
) : LiquidControlGroupScope {

    @Composable
    override fun Item(
        onClick: () -> Unit,
        enabled: Boolean,
        modifier: Modifier,
        content: @Composable RowScope.() -> Unit
    ) {
        val interactionSource = remember { MutableInteractionSource() }
        val haptics = LocalLiquidHapticsController.current
        Row(
            modifier = modifier
                .fillMaxHeight()
                .alpha(if (enabled) 1f else 0.4f)
                .liquidInteractivePress(enabled = enabled, physics = physics, shape = RectangleShape)
                .clickable(
                    enabled = enabled,
                    role = Role.Button,
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = {
                        haptics.perform(LiquidHapticSource.Button, LiquidSensoryFeedback.Impact)
                        onClick()
                    }
                )
                .padding(horizontal = dimensions.itemHorizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                content()
            }
        }
    }

    @Composable
    override fun Divider() {
        Box(
            modifier = Modifier
                .width(dimensions.dividerThickness)
                .height(dimensions.dividerHeight)
                .background(dividerColor)
        )
    }
}

/**
 * Compact capsule cluster of related Liquid Glass actions separated by hairline dividers,
 * aligned with SwiftUI `ControlGroup`. Supports `Modifier.liquidMetaball(...)` fusion.
 */
@Composable
fun LiquidControlGroup(
    modifier: Modifier = Modifier,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    shape: Shape = Capsule(),
    style: LiquidGlassStyle = LiquidGlassDefaults.regular(isDark = LiquidTheme.isDark, interactive = true),
    contentColor: Color = LocalLiquidColorScheme.current.onGlass,
    dividerColor: Color = if (!LiquidTheme.isDark) Color.Black.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.16f),
    dimensions: LiquidControlGroupDimensions = LiquidControlGroupDefaults.dimensions(),
    physics: LiquidButtonPhysics = LiquidButtonDefaults.physics(pressedScale = 1.028f, maxPullOffsetDp = 1.2f),
    content: @Composable LiquidControlGroupScope.() -> Unit
) {
    val accessibility = LocalLiquidAccessibility.current
    val outerPressState = rememberLiquidPressState()
    val outerPhysics = remember(physics) {
        physics.copy(
            pressedScale = 1.022f,
            maxPullOffsetDp = 1.2f,
            maxStretchRatio = 0.025f
        )
    }
    val scope = remember(dimensions, contentColor, dividerColor, physics) {
        LiquidControlGroupScopeImpl(
            dimensions = dimensions,
            contentColor = contentColor,
            dividerColor = dividerColor,
            physics = physics
        )
    }

    LiquidGlassSurface(
        modifier = modifier
            .height(dimensions.height)
            .liquidPressTracker(pressState = outerPressState, enabled = true, physics = outerPhysics),
        backdrop = backdrop,
        shape = shape,
        style = style,
        contentColor = contentColor,
        accessibility = accessibility,
        contentAlignment = Alignment.Center,
        isolateBackdrop = true,
        scaleObserver = {
            outerPressState.progress
            outerPressState.pullXAnim.value
            outerPressState.pullYAnim.value
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .clip(shape)
                .padding(horizontal = dimensions.horizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(dimensions.itemSpacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            scope.content()
        }
    }
}
