package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.padding
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.Capsule
import io.github.opalusui.opalus.ui.liquid.LiquidTabBar
import io.github.opalusui.opalus.ui.liquid.LiquidTabBarColors
import io.github.opalusui.opalus.ui.liquid.LiquidTabBarDefaults
import io.github.opalusui.opalus.ui.liquid.LiquidTabBarDimensions
import io.github.opalusui.opalus.ui.liquid.LiquidTabBarEvents
import io.github.opalusui.opalus.ui.liquid.LiquidTabBarOptics
import io.github.opalusui.opalus.ui.liquid.LiquidTabBarPhysics
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidRenderQuality
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidBackdrop
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidGlassOpticsOverride
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidRenderQuality

@Immutable
data class LiquidSegmentedControlColors(
    val containerColor: Color,
    val containerBorderColor: Color,
    val selectedPillColor: Color,
    val selectedActiveTint: Color,
    val selectedBorderColor: Color,
    val selectedContentColor: Color,
    val unselectedContentColor: Color
)

@Immutable
data class LiquidSegmentedControlDimensions(
    val containerHeight: Dp = 46.dp,
    val platterHeight: Dp = 36.dp,
    val indicatorIdleHeight: Dp = 30.dp,
    val indicatorActiveHeightScale: Float = 1.44f,
    val indicatorActiveWidthScale: Float = 1.0f,
    val horizontalPadding: Dp = 3.dp,
    val borderWidth: Dp = 0.5.dp,
    val indicatorBorderWidth: Dp = 0.5.dp
)

@Immutable
data class LiquidSegmentedControlOptics(
    val platterBlur: Dp = 4.dp,
    val platterRefractionHeight: Dp = 10.dp,
    val platterRefractionAmount: Dp = 6.dp,
    val platterHighlightAlpha: Float = 0.42f,
    val indicatorRefractionHeightMin: Dp = 5.dp,
    val indicatorRefractionHeightMax: Dp = 14.dp,
    val indicatorRefractionAmount: Dp = 12.dp,
    val indicatorHighlightAlpha: Float = 0.56f,
    val indicatorShadowRadius: Dp = 8.dp,
    val indicatorShadowOffsetY: Dp = 2.dp,
    val indicatorShadowAlpha: Float = 0.16f,
    val indicatorInnerShadowRadius: Dp = 0.dp,
    val indicatorInnerShadowAlpha: Float = 0f,
    val chromaticAberration: Boolean = true,
    val adaptiveLuminance: Boolean = true
)

@Immutable
data class LiquidSegmentedControlShapes(
    val containerShape: Shape = Capsule(),
    val indicatorShape: Shape = Capsule()
)

object LiquidSegmentedControlDefaults {

    @Composable
    fun colors(
        isDark: Boolean = LiquidTheme.isDark,
        containerColor: Color = if (!isDark) Color.White.copy(alpha = 0.56f) else Color(0xFF767680).copy(alpha = 0.24f),
        containerBorderColor: Color = if (!isDark) Color.Black.copy(alpha = 0.08f) else Color.Transparent,
        selectedPillColor: Color = if (!isDark) Color.Black.copy(alpha = 0.09f) else Color.White.copy(alpha = 0.22f),
        selectedActiveTint: Color = Color.White.copy(alpha = 0.06f),
        selectedBorderColor: Color = if (!isDark) Color.White.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.22f),
        selectedContentColor: Color = if (!isDark) Color.Black else Color.White,
        unselectedContentColor: Color = if (!isDark) Color.Black.copy(alpha = 0.78f) else Color(0xFFEBEBF5).copy(alpha = 0.76f)
    ): LiquidSegmentedControlColors = LiquidSegmentedControlColors(
        containerColor = containerColor,
        containerBorderColor = containerBorderColor,
        selectedPillColor = selectedPillColor,
        selectedActiveTint = selectedActiveTint,
        selectedBorderColor = selectedBorderColor,
        selectedContentColor = selectedContentColor,
        unselectedContentColor = unselectedContentColor
    )

    fun dimensions(): LiquidSegmentedControlDimensions = LiquidSegmentedControlDimensions()

    fun optics(isDark: Boolean = false): LiquidSegmentedControlOptics = LiquidSegmentedControlOptics(
        platterHighlightAlpha = if (!isDark) 0.42f else 0.28f,
        indicatorShadowAlpha = if (!isDark) 0.20f else 0.36f,
        indicatorHighlightAlpha = if (!isDark) 0.68f else 0.56f
    )

    fun physics(): LiquidTabBarPhysics = LiquidTabBarDefaults.physics(
        activeItemScale = 1.06f,
        itemActiveScale = 1.02f,
        growDampingRatio = 0.62f,
        shrinkDampingRatio = 0.72f,
        dropletElasticity = 0.45f
    )

    fun shapes(
        containerShape: Shape = Capsule(),
        indicatorShape: Shape = Capsule()
    ): LiquidSegmentedControlShapes = LiquidSegmentedControlShapes(
        containerShape = containerShape,
        indicatorShape = indicatorShape
    )
}

/**
 * iOS 26/27 Liquid Glass segmented control built directly on top of [LiquidTabBar], sharing
 * identical droplet physics, optical lens refraction, shadow handling, metaball integration,
 * and smooth 1.0x raster text scaling.
 */
/**
 * Value-bound overload of [LiquidSegmentedControl] aligned with SwiftUI `Picker(selection: Binding<T>)`.
 */
@Composable
fun <T> LiquidSegmentedControl(
    items: List<T>,
    selectedItem: T,
    onSelectedItemChange: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    solidSurface: Boolean = false,
    onSegmentCrossed: ((T) -> Unit)? = null,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    colors: LiquidSegmentedControlColors = LiquidSegmentedControlDefaults.colors(),
    dimensions: LiquidSegmentedControlDimensions = LiquidSegmentedControlDefaults.dimensions(),
    optics: LiquidSegmentedControlOptics = LiquidSegmentedControlDefaults.optics(isDark = LiquidTheme.isDark),
    physics: LiquidTabBarPhysics = LiquidSegmentedControlDefaults.physics(),
    shapes: LiquidSegmentedControlShapes = LiquidSegmentedControlDefaults.shapes(),
    itemContent: @Composable (item: T, selected: Boolean) -> Unit
) {
    if (items.isEmpty()) return
    val resolvedIndex = items.indexOf(selectedItem).coerceAtLeast(0)
    LiquidSegmentedControl(
        items = items,
        selectedIndex = resolvedIndex,
        onSelectedIndexChange = { _, item -> onSelectedItemChange(item) },
        modifier = modifier,
        enabled = enabled,
        solidSurface = solidSurface,
        onSegmentCrossed = onSegmentCrossed?.let { cb -> { _, item -> cb(item) } },
        backdrop = backdrop,
        colors = colors,
        dimensions = dimensions,
        optics = optics,
        physics = physics,
        shapes = shapes,
        itemContent = { _, item, selected -> itemContent(item, selected) }
    )
}

@Composable
fun <T> LiquidSegmentedControl(
    items: List<T>,
    selectedIndex: Int,
    onSelectedIndexChange: (index: Int, item: T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    solidSurface: Boolean = false,
    onSegmentCrossed: ((index: Int, item: T) -> Unit)? = null,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    colors: LiquidSegmentedControlColors = LiquidSegmentedControlDefaults.colors(),
    dimensions: LiquidSegmentedControlDimensions = LiquidSegmentedControlDefaults.dimensions(),
    optics: LiquidSegmentedControlOptics = LiquidSegmentedControlDefaults.optics(isDark = LiquidTheme.isDark),
    physics: LiquidTabBarPhysics = LiquidSegmentedControlDefaults.physics(),
    shapes: LiquidSegmentedControlShapes = LiquidSegmentedControlDefaults.shapes(),
    itemContent: @Composable (index: Int, item: T, selected: Boolean) -> Unit
) {
    if (items.isEmpty()) return
    val isDarkTheme = LiquidTheme.isDark
    val accessibility = LocalLiquidAccessibility.current
    val opticsOverride = LocalLiquidGlassOpticsOverride.current
    val quality = LocalLiquidRenderQuality.current
    val safeSelectedIndex = selectedIndex.coerceIn(0, items.lastIndex)
    val useSolid = solidSurface || accessibility.reduceTransparency || quality == LiquidRenderQuality.Solid

    val effectiveContainerColor = if (useSolid) {
        if (!isDarkTheme) Color(0xFFE5E5EA) else Color(0xFF2C2C2E)
    } else {
        colors.containerColor
    }
    val effectiveContainerBorder = if (accessibility.increaseContrast) {
        if (!isDarkTheme) Color.Black else Color.White
    } else if (solidSurface) {
        if (!isDarkTheme) Color.Black.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.10f)
    } else {
        colors.containerBorderColor
    }
    val effectiveSelectedPillColor = if (useSolid) {
        if (!isDarkTheme) Color.White else Color(0xFF48484A)
    } else {
        colors.selectedPillColor
    }
    val effectiveSelectedBorderColor = if (accessibility.increaseContrast) {
        if (!isDarkTheme) Color.Black else Color.White
    } else {
        colors.selectedBorderColor
    }
    val effectiveUnselectedContentColor = if (accessibility.increaseContrast) {
        if (!isDarkTheme) Color.Black else Color.White
    } else {
        colors.unselectedContentColor
    }

    val tabBarColors = LiquidTabBarColors(
        platterColor = effectiveContainerColor,
        platterBorderColor = effectiveContainerBorder,
        indicatorIdleColor = effectiveSelectedPillColor,
        indicatorActiveTint = colors.selectedActiveTint,
        indicatorBorderColor = effectiveSelectedBorderColor,
        activeItemColor = colors.selectedContentColor,
        inactiveItemColor = effectiveUnselectedContentColor
    )
    val tabBarDimensions = LiquidTabBarDimensions(
        containerHeight = dimensions.containerHeight,
        platterHeight = dimensions.platterHeight,
        indicatorIdleHeight = dimensions.indicatorIdleHeight,
        indicatorActiveHeightScale = dimensions.indicatorActiveHeightScale,
        indicatorActiveWidthScale = dimensions.indicatorActiveWidthScale,
        horizontalPadding = dimensions.horizontalPadding,
        borderWidth = if (accessibility.increaseContrast) dimensions.borderWidth.coerceAtLeast(1.dp) else dimensions.borderWidth,
        indicatorBorderWidth = if (accessibility.increaseContrast) dimensions.indicatorBorderWidth.coerceAtLeast(1.dp) else dimensions.indicatorBorderWidth
    )
    val tabBarOptics = LiquidTabBarOptics(
        platterBlur = optics.platterBlur,
        platterRefractionHeight = optics.platterRefractionHeight,
        platterRefractionAmount = optics.platterRefractionAmount,
        platterHighlightAlpha = optics.platterHighlightAlpha,
        indicatorRefractionHeightMin = optics.indicatorRefractionHeightMin,
        indicatorRefractionHeightMax = opticsOverride?.refractionHeight ?: optics.indicatorRefractionHeightMax,
        indicatorRefractionAmount = opticsOverride?.refractionAmount ?: optics.indicatorRefractionAmount,
        indicatorHighlightAlpha = opticsOverride?.highlightAlpha ?: optics.indicatorHighlightAlpha,
        indicatorShadowRadius = optics.indicatorShadowRadius,
        indicatorShadowOffsetY = optics.indicatorShadowOffsetY,
        indicatorShadowAlpha = optics.indicatorShadowAlpha,
        indicatorInnerShadowRadius = optics.indicatorInnerShadowRadius,
        indicatorInnerShadowAlpha = optics.indicatorInnerShadowAlpha,
        chromaticAberration = opticsOverride?.chromaticAberration ?: optics.chromaticAberration,
        adaptiveLuminance = opticsOverride?.adaptiveLuminance ?: optics.adaptiveLuminance
    )
    val tabBarEvents = remember(items, onSegmentCrossed) {
        LiquidTabBarEvents(
            onTabCrossed = { _, toIndex ->
                items.getOrNull(toIndex)?.let { onSegmentCrossed?.invoke(toIndex, it) }
            }
        )
    }

    CompositionLocalProvider(
        io.github.opalusui.opalus.ui.liquid.LocalLiquidTabBarIsSegmentedControl provides true
    ) {
        LiquidTabBar(
            items = items,
            selectedTabIndex = { safeSelectedIndex },
            onTabSelected = onSelectedIndexChange,
            backdrop = backdrop,
            modifier = modifier,
            enabled = enabled,
            solidSurface = useSolid,
            colors = tabBarColors,
            dimensions = tabBarDimensions,
            optics = tabBarOptics,
            physics = physics,
            events = tabBarEvents,
            barShape = shapes.containerShape,
            indicatorShape = shapes.indicatorShape,
            inactiveItem = { index, item ->
                val color by animateColorAsState(
                    targetValue = effectiveUnselectedContentColor,
                    animationSpec = tween(durationMillis = 180),
                    label = "LiquidSegmentUnselectedColor"
                )
                CompositionLocalProvider(LocalContentColor provides color) {
                    itemContent(index, item, false)
                }
            },
            activeItem = { index, item ->
                val color by animateColorAsState(
                    targetValue = colors.selectedContentColor,
                    animationSpec = tween(durationMillis = 180),
                    label = "LiquidSegmentSelectedColor"
                )
                CompositionLocalProvider(LocalContentColor provides color) {
                    itemContent(index, item, true)
                }
            }
        )
    }
}

/**
 * Convenience string-label overload for [LiquidSegmentedControl].
 */
@Composable
fun LiquidSegmentedControl(
    items: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (index: Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    solidSurface: Boolean = false,
    onSegmentCrossed: ((index: Int) -> Unit)? = null,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    colors: LiquidSegmentedControlColors = LiquidSegmentedControlDefaults.colors(),
    dimensions: LiquidSegmentedControlDimensions = LiquidSegmentedControlDefaults.dimensions(),
    optics: LiquidSegmentedControlOptics = LiquidSegmentedControlDefaults.optics(isDark = LiquidTheme.isDark),
    physics: LiquidTabBarPhysics = LiquidSegmentedControlDefaults.physics(),
    shapes: LiquidSegmentedControlShapes = LiquidSegmentedControlDefaults.shapes()
) {
    LiquidSegmentedControl(
        items = items,
        selectedIndex = selectedIndex,
        onSelectedIndexChange = { index, _ -> onSelectedIndexChange(index) },
        modifier = modifier,
        enabled = enabled,
        solidSurface = solidSurface,
        onSegmentCrossed = onSegmentCrossed?.let { cb -> { index, _ -> cb(index) } },
        backdrop = backdrop,
        colors = colors,
        dimensions = dimensions,
        optics = optics,
        physics = physics,
        shapes = shapes
    ) { _, label, _ ->
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 3.dp)
        )
    }
}
