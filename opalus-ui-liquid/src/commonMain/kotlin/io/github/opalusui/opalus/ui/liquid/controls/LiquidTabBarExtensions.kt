package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.Capsule
import io.github.opalusui.opalus.ui.liquid.LiquidMetaballContainer
import io.github.opalusui.opalus.ui.liquid.LiquidMetaballDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassStyle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassSurface
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassVariant
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidSensoryFeedback
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidBackdrop
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidColorScheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidGlassOpticsOverride
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidHapticSource
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidHapticsController
import io.github.opalusui.opalus.ui.liquid.liquidMetaball
import io.github.opalusui.opalus.ui.liquid.rememberLiquidMetaballGroupState
import kotlin.math.pow

/**
 * Floating capsule accessory bar aligned with SwiftUI iOS 26 `.tabViewBottomAccessory`
 * (e.g. Apple Music mini-player floating directly above [io.github.opalusui.opalus.ui.liquid.LiquidTabBar]).
 * Reuses [LiquidGlassSurface].
 */
@Composable
fun LiquidTabBarBottomAccessory(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    surfaceStyle: LiquidGlassStyle? = null
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current
    val resolvedStyle = surfaceStyle ?: LiquidGlassDefaults.regular(isDark = isDark, interactive = onClick != null)

    LiquidGlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        backdrop = backdrop,
        shape = Capsule(),
        style = resolvedStyle,
        contentColor = scheme.onGlass,
        accessibility = accessibility,
        isolateBackdrop = true
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .then(if (onClick != null) Modifier.clip(Capsule()).clickable(onClick = onClick) else Modifier)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (leading != null) leading()
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.onGlass,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrEmpty()) {
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = scheme.onGlassSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (trailing != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    content = trailing
                )
            }
        }
    }
}

/**
 * Detached circular iOS 26 search orb aligned with SwiftUI `Tab(role: .search)`.
 * Continuously morphs between a circular glass orb and an expanded [Capsule] search bar
 * with a two-way Liquid Metaball `Cancel` droplet bud-off and merge-back.
 */
@Composable
fun LiquidTabSearchOrb(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search",
    height: Dp = 54.dp,
    expandedWidth: Dp = 360.dp,
    cancelText: String = "Cancel",
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    surfaceStyle: LiquidGlassStyle? = null,
    cancelContent: (@Composable () -> Unit)? = null
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current
    val haptics = LocalLiquidHapticsController.current
    val opticsOverride = LocalLiquidGlassOpticsOverride.current
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    var isFocused by remember { mutableStateOf(false) }

    LaunchedEffect(expanded) {
        if (expanded) {
            try { focusRequester.requestFocus() } catch (_: Throwable) {}
        } else {
            focusManager.clearFocus()
        }
    }

    val morphProgress by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.80f, stiffness = 260f, visibilityThreshold = 0.0005f),
        label = "LiquidTabSearchOrbMorph"
    )
    val clampedP = morphProgress.coerceIn(0f, 1f)

    val density = LocalDensity.current
    var measuredCancelWidthPx by remember(cancelText) { mutableIntStateOf(0) }
    val cancelWidth = if (measuredCancelWidthPx > 0) {
        with(density) { measuredCancelWidthPx.toDp() }
    } else {
        84.dp
    }
    val finalGap = 18.dp
    val metaballSpacing = 16.dp

    val isSolidMode = surfaceStyle?.variant == LiquidGlassVariant.Solid
    val glassStyle = surfaceStyle ?: defaultSearchGlassStyle(isDark)
    val metaballState = rememberLiquidMetaballGroupState(
        spacing = metaballSpacing,
        physics = LiquidMetaballDefaults.physics(bridgeStrength = 1.0f),
        colors = LiquidMetaballDefaults.colors(
            isDark = isDark,
            surfaceColor = when {
                isSolidMode -> surfaceStyle.surfaceColor.copy(alpha = 1f)
                accessibility.reduceTransparency -> if (!isDark) Color.White else Color(0xFF1C1C1E)
                surfaceStyle != null -> surfaceStyle.surfaceColor
                else -> Color.White.copy(
                    alpha = if (opticsOverride != null && !opticsOverride.surfaceAlpha.isNaN()) {
                        opticsOverride.surfaceAlpha.coerceIn(0f, 1f)
                    } else if (!isDark) {
                        0.30f
                    } else {
                        0.14f
                    }
                )
            },
            borderColor = when {
                isSolidMode -> surfaceStyle.borderColor
                surfaceStyle != null -> surfaceStyle.borderColor
                !isDark -> Color.White.copy(alpha = 0.22f)
                else -> Color.White.copy(alpha = 0.08f)
            }
        ),
        optics = LiquidMetaballDefaults.optics(
            isDark = isDark,
            blurRadius = if (isSolidMode || accessibility.reduceTransparency) 0.dp else (opticsOverride?.blurRadius ?: surfaceStyle?.optics?.blurRadius ?: 10.dp),
            refractionHeight = if (isSolidMode) 0.dp else (opticsOverride?.refractionHeight ?: surfaceStyle?.optics?.refractionHeight ?: 12.dp),
            refractionAmount = if (isSolidMode) 0.dp else (opticsOverride?.refractionAmount ?: surfaceStyle?.optics?.refractionAmount ?: 10.dp),
            chromaticAberration = if (isSolidMode) false else (opticsOverride?.chromaticAberration ?: surfaceStyle?.optics?.chromaticAberration ?: false),
            adaptiveLuminance = if (isSolidMode) false else (opticsOverride?.adaptiveLuminance ?: false),
            highlightAlpha = if (isSolidMode || accessibility.reduceTransparency) 0f else (opticsOverride?.highlightAlpha ?: surfaceStyle?.optics?.highlightAlpha ?: if (!isDark) 0.42f else 0.28f),
            highlightWidth = 0.85.dp,
            borderWidth = 0.5.dp,
            shadowAlpha = opticsOverride?.shadowAlpha ?: surfaceStyle?.optics?.shadowAlpha ?: (if (!isDark) 0.08f else 0.22f),
            innerShadowAlpha = 0f
        )
    )

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.CenterEnd
    ) {
        val targetExpandedWidth = if (constraints.hasFixedWidth) {
            maxWidth
        } else {
            expandedWidth.coerceAtMost(maxWidth)
        }
        val currentWidth = lerp(height, targetExpandedWidth.coerceAtLeast(height), clampedP)

        val cancelProgress = ((clampedP - 0.30f) / 0.70f).coerceIn(0f, 1f)
        val cancelShrink = 1f - (1f - cancelProgress).pow(2.2f)
        val maxCancelReserve = (currentWidth - height).coerceAtLeast(0.dp)
        val reserved = ((cancelWidth + finalGap) * cancelShrink).coerceAtMost(maxCancelReserve)
        val fieldWidth = (currentWidth - reserved).coerceAtLeast(height)
        val currentGap = (currentWidth - cancelWidth) - fieldWidth
        val fadeStartGap = 6.dp
        val fadeEndGap = (finalGap - 1.dp).coerceAtLeast(fadeStartGap + 1.dp)
        val cancelRevealT = ((currentGap - fadeStartGap) / (fadeEndGap - fadeStartGap)).coerceIn(0f, 1f)
        val cancelRevealAlpha = cancelRevealT * cancelRevealT * (3f - 2f * cancelRevealT)
        val cancelAlpha = ((cancelProgress - 0.04f) / 0.26f).coerceIn(0f, 1f)
        val cancelActive = expanded && cancelProgress > 0.20f

        LiquidMetaballContainer(
            state = metaballState,
            backdrop = backdrop,
            modifier = Modifier
                .width(currentWidth)
                .height(height)
        ) {
            LiquidButton(
                onClick = {
                    if (!cancelActive) return@LiquidButton
                    haptics.perform(LiquidHapticSource.SearchBar, LiquidSensoryFeedback.Selection)
                    onQueryChange("")
                    focusManager.clearFocus()
                    onExpandedChange(false)
                },
                enabled = true,
                style = LiquidButtonStyle.Glass,
                size = LiquidButtonSize.Medium,
                role = LiquidButtonRole.Cancel,
                backdrop = backdrop,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .widthIn(min = height)
                    .height(height)
                    .onSizeChanged { size ->
                        if (size.width > 0 && size.width != measuredCancelWidthPx) {
                            measuredCancelWidthPx = size.width
                        }
                    }
                    .liquidMetaball(
                        state = metaballState,
                        key = "orbSearchCancel",
                        unionId = "orbSearchCluster",
                        alpha = { cancelAlpha }
                    )
                    .alpha(cancelAlpha)
            ) {
                val baseColor = LocalContentColor.current
                val fadedColor = baseColor.copy(alpha = baseColor.alpha * cancelRevealAlpha)
                CompositionLocalProvider(LocalContentColor provides fadedColor) {
                    if (cancelContent != null) {
                        cancelContent()
                    } else {
                        Text(
                            text = cancelText,
                            color = fadedColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            LiquidGlassSurface(
                modifier = Modifier
                    .width(fieldWidth)
                    .height(height)
                    .liquidMetaball(
                        state = metaballState,
                        key = "orbSearchField",
                        unionId = "orbSearchCluster"
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        if (!expanded) {
                            haptics.perform(LiquidHapticSource.SearchBar, LiquidSensoryFeedback.Selection)
                            onExpandedChange(true)
                        } else {
                            try { focusRequester.requestFocus() } catch (_: Throwable) {}
                        }
                    },
                backdrop = backdrop,
                shape = Capsule(),
                style = glassStyle,
                contentColor = scheme.onGlass,
                accessibility = accessibility,
                contentAlignment = Alignment.CenterStart,
                isolateBackdrop = true,
                scaleObserver = {
                    if (clampedP < -1f) Unit
                }
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    val iconSize = lerp(20.dp, 16.dp, clampedP)
                    val iconStartPad = lerp((height - 20.dp) / 2f, 15.dp, (clampedP / 0.45f).coerceIn(0f, 1f))
                    LiquidGlyphSearch(
                        size = iconSize,
                        tint = if (expanded && isFocused) scheme.accent else scheme.onGlass,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = iconStartPad)
                    )

                    if (clampedP > 0.20f) {
                        val contentAlpha = ((clampedP - 0.22f) / 0.36f).coerceIn(0f, 1f)
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { alpha = contentAlpha }
                                .padding(start = 39.dp, end = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (query.isEmpty()) {
                                    Text(
                                        text = placeholder,
                                        fontSize = 15.sp,
                                        color = scheme.onGlassSecondary.copy(alpha = 0.72f),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Clip
                                    )
                                }
                                val orbSearchState = rememberSyncedTextFieldState(query, onQueryChange)
                                BasicTextField(
                                    state = orbSearchState,
                                    lineLimits = TextFieldLineLimits.SingleLine,
                                    textStyle = TextStyle(
                                        color = scheme.onGlass,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Normal
                                    ),
                                    cursorBrush = SolidColor(scheme.accent),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    onKeyboardAction = {
                                        haptics.perform(LiquidHapticSource.SearchBar, LiquidSensoryFeedback.Impact)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .focusRequester(focusRequester)
                                        .onFocusChanged { isFocused = it.isFocused }
                                )
                            }
                            if (query.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isDark) Color.White.copy(alpha = 0.22f)
                                            else Color.Black.copy(alpha = 0.14f)
                                        )
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) {
                                            haptics.perform(LiquidHapticSource.SearchBar, LiquidSensoryFeedback.Selection)
                                            onQueryChange("")
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    LiquidGlyphClose(size = 10.dp, tint = scheme.onGlass)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
