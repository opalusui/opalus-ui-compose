package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.Capsule
import com.kyant.shapes.RoundedRectangle
import io.github.opalusui.opalus.ui.liquid.LiquidMetaballContainer
import io.github.opalusui.opalus.ui.liquid.LiquidMetaballDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassStyle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassSurface
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassVariant
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidSensoryFeedback
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidRenderQuality
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidBackdrop
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidColorScheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidGlassOpticsOverride
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidHapticSource
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidHapticsController
import io.github.opalusui.opalus.ui.liquid.liquidMetaball
import io.github.opalusui.opalus.ui.liquid.rememberLiquidMetaballGroupState

@Composable
internal fun defaultSearchGlassStyle(isDark: Boolean): LiquidGlassStyle =
    if (LiquidTheme.renderQuality == LiquidRenderQuality.Frosted) {
        LiquidGlassDefaults.clear(isDark = isDark, interactive = true)
    } else {
        LiquidGlassDefaults.regular(
            isDark = isDark,
            interactive = true,
            borderColor = if (!isDark) Color.White.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.16f)
        )
    }

/**
 * Placement side for the Cancel pill that buds off [LiquidSearchBar].
 */
enum class LiquidSearchCancelPosition {
    /** Standard iOS trailing side (right in LTR). */
    End,

    /** Leading side (left in LTR). */
    Start
}

/**
 * Mirrors SwiftUI `SearchScopeActivation` controlling when [LiquidSearchBar] reveals scope pills.
 */
enum class LiquidSearchScopeActivation {
    /** Reveal scopes whenever search is presented/focused or has text/tokens. */
    OnSearchPresentation,

    /** Reveal scopes only once text or tokens are present. */
    OnTextEntry,

    /** Always keep scopes visible beneath the search bar. */
    Always
}

/**
 * Mirrors SwiftUI `.searchable(text:tokens:)` discrete removable filter token inside the search bar.
 */
@Immutable
data class LiquidSearchToken(
    val id: String,
    val label: String,
    val tint: Color = Color.Unspecified
)

/**
 * Mirrors SwiftUI `.searchSuggestions` + `.searchCompletion(_:)`.
 */
@Immutable
data class LiquidSearchSuggestion(
    val title: String,
    val subtitle: String? = null,
    val completionText: String = title,
    val token: LiquidSearchToken? = null
)

/**
 * Floating Liquid Glass search bar aligned with SwiftUI `.searchable` on iOS 26/27.
 *
 * Supports:
 * - Programmatic presentation (`isPresented` / `onPresentedChange`, matching `.searchable(isPresented:)`)
 * - Two-way water-droplet liquid bridge (拉丝) on both **split** and **merge** for the Cancel pill
 *   on either [LiquidSearchCancelPosition.End] or [LiquidSearchCancelPosition.Start]
 * - Inline removable [LiquidSearchToken] pills (matching `.searchable(text:tokens:)`)
 * - Integrated scope picker via [LiquidSegmentedControl] (matching `.searchScopes(_:activation:)`)
 * - Floating Liquid Glass suggestion popover (matching `.searchSuggestions` + `.searchCompletion`)
 * - Optional dictation / voice trigger ([onVoiceClick]) that swaps with the clear button when typing
 */
@Composable
fun LiquidSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search",
    enabled: Boolean = true,
    isPresented: Boolean? = null,
    onPresentedChange: ((Boolean) -> Unit)? = null,
    showCancelButton: Boolean = true,
    cancelText: String = "Cancel",
    cancelPosition: LiquidSearchCancelPosition = LiquidSearchCancelPosition.End,
    tokens: List<LiquidSearchToken> = emptyList(),
    onTokenRemove: ((LiquidSearchToken) -> Unit)? = null,
    scopes: List<String> = emptyList(),
    selectedScopeIndex: Int = 0,
    onScopeSelected: ((Int) -> Unit)? = null,
    scopeActivation: LiquidSearchScopeActivation = LiquidSearchScopeActivation.OnSearchPresentation,
    suggestions: List<LiquidSearchSuggestion> = emptyList(),
    onSuggestionSelected: ((LiquidSearchSuggestion) -> Unit)? = null,
    onVoiceClick: (() -> Unit)? = null,
    onSubmit: ((String) -> Unit)? = null,
    onFocusChanged: ((Boolean) -> Unit)? = null,
    onCancel: (() -> Unit)? = null,
    height: Dp = 44.dp,
    tint: Color = Color.Unspecified,
    surfaceStyle: LiquidGlassStyle? = null,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    cancelContent: (@Composable () -> Unit)? = null,
    suggestionTokenBadge: (@Composable (LiquidSearchToken) -> Unit)? = null
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current
    val haptics = LocalLiquidHapticsController.current
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    val activeTint = if (tint != Color.Unspecified) tint else scheme.accent
    var isFocused by remember { mutableStateOf(false) }

    // Sync programmatic `isPresented` binding with actual TextField focus
    LaunchedEffect(isPresented) {
        when (isPresented) {
            true -> if (!isFocused && enabled) {
                try { focusRequester.requestFocus() } catch (_: Throwable) {}
            }
            false -> if (isFocused) {
                focusManager.clearFocus()
            }
            null -> Unit
        }
    }

    val isSearching = when (isPresented) {
        true -> true
        false -> false
        null -> isFocused || query.isNotEmpty() || tokens.isNotEmpty()
    }
    val cancelExpanded = showCancelButton && isSearching

    // Smooth, critically damped-leaning spring with linear shrink mapping and zero velocity
    // stretch so the leading/trailing edges never jitter horizontally on expand or collapse,
    // while still dwelling visibly inside the 0..18dp metaball bridge zone in both directions.
    val isSolidMode = surfaceStyle?.variant == LiquidGlassVariant.Solid
    val isLiquidQuality = LiquidTheme.renderQuality == LiquidRenderQuality.Liquid && !isSolidMode
    val splitProgressState = animateFloatAsState(
        targetValue = if (cancelExpanded) 1f else 0f,
        animationSpec = if (isLiquidQuality) {
            spring(dampingRatio = 0.86f, stiffness = 135f, visibilityThreshold = 0.0005f)
        } else if (cancelExpanded) {
            tween(durationMillis = 360, easing = FastOutSlowInEasing)
        } else {
            // Delay field expansion slightly on close so the Cancel pill clearly fades out
            // in place instead of being wiped over by the opaque Frosted/Solid search field.
            tween(durationMillis = 360, delayMillis = 100, easing = FastOutSlowInEasing)
        },
        label = "LiquidSearchDropletSplit"
    )
    val frostedCancelAlphaState = animateFloatAsState(
        targetValue = if (cancelExpanded) 1f else 0f,
        animationSpec = if (cancelExpanded) {
            tween(durationMillis = 300, delayMillis = 90, easing = FastOutSlowInEasing)
        } else {
            tween(durationMillis = 260, easing = FastOutSlowInEasing)
        },
        label = "FrostedSolidSearchCancelFade"
    )
    val frostedCancelAlpha = frostedCancelAlphaState.value.coerceIn(0f, 1f)
    val clampedP = splitProgressState.value.coerceIn(0f, 1f)
    val shrinkP = clampedP

    val density = LocalDensity.current
    var measuredCancelWidthPx by remember(cancelText) { mutableIntStateOf(0) }
    val cancelWidth = if (measuredCancelWidthPx > 0) {
        with(density) { measuredCancelWidthPx.toDp() }
    } else {
        88.dp
    }
    val finalGap = 20.dp
    val metaballSpacing = 18.dp // connectGap ≈ 14.8dp, breakGap = 18dp; finalGap = 20dp snaps cleanly apart

    val glassStyle = surfaceStyle ?: defaultSearchGlassStyle(isDark)

    val opticsOverride = LocalLiquidGlassOpticsOverride.current
    val metaballState = rememberLiquidMetaballGroupState(
        spacing = metaballSpacing,
        physics = LiquidMetaballDefaults.physics(
            bridgeStrength = 1.0f,
            velocityStretchFactor = 0f
        ),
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

    val showScopes = scopes.isNotEmpty() && when (scopeActivation) {
        LiquidSearchScopeActivation.Always -> true
        LiquidSearchScopeActivation.OnSearchPresentation -> isSearching
        LiquidSearchScopeActivation.OnTextEntry -> query.isNotEmpty() || tokens.isNotEmpty()
    }
    val showSuggestions = isSearching && suggestions.isNotEmpty()


    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val searchRowContent: @Composable BoxScope.() -> Unit = {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height)
            ) {
                val totalW = maxWidth
                val reserved = (cancelWidth + finalGap) * shrinkP
                val fieldWidth = (totalW - reserved).coerceAtLeast(120.dp)
                val fieldOffsetX = if (cancelPosition == LiquidSearchCancelPosition.Start) {
                    (totalW - fieldWidth).coerceAtLeast(0.dp)
                } else {
                    0.dp
                }

                // Real-time edge-to-edge gap in dp between the search field and the measured Cancel pill.
                // Driving fade directly from actual geometric gap (instead of a hardcoded progress constant)
                // keeps pre-merge fade timing identical regardless of cancel label width ("取消", "Cancel",
                // "キャンセル", icons) and regardless of Start vs End placement.
                val currentGap = if (cancelPosition == LiquidSearchCancelPosition.Start) {
                    fieldOffsetX - cancelWidth
                } else {
                    (totalW - cancelWidth) - fieldWidth
                }
                val fadeStartGap = 7.dp
                val fadeEndGap = (finalGap - 1.dp).coerceAtLeast(fadeStartGap + 1.dp)
                val cancelRevealT = ((currentGap - fadeStartGap) / (fadeEndGap - fadeStartGap)).coerceIn(0f, 1f)
                val cancelRevealAlpha = cancelRevealT * cancelRevealT * (3f - 2f * cancelRevealT)
                val cancelActive = cancelRevealAlpha > 0.2f
                val cancelMetaballAlpha = if (isLiquidQuality) {
                    if (clampedP > 0.002f) 1f else 0f
                } else {
                    cancelRevealAlpha
                }
                // In Liquid quality mode, keep the Cancel glass body at full presence (1f) whenever
                // splitProgress > 0 so it physically splits/merges via the liquid metaball bridge,
                // while fading its label/icon color via cancelRevealAlpha (gone BEFORE metaball merge).
                // In Frosted / Solid modes, bypass metaball and fade the entire Cancel pill via the
                // exact same cancelRevealAlpha window (reverse timing on open).
                LiquidButton(
                    onClick = {
                        if (!cancelActive) return@LiquidButton
                        haptics.perform(LiquidHapticSource.SearchBar, LiquidSensoryFeedback.Selection)
                        onQueryChange("")
                        focusManager.clearFocus()
                        onPresentedChange?.invoke(false)
                        onCancel?.invoke()
                    },
                    enabled = enabled,
                    style = LiquidButtonStyle.Glass,
                    size = LiquidButtonSize.Medium,
                    role = LiquidButtonRole.Cancel,
                    backdrop = backdrop,
                    modifier = Modifier
                        .align(
                            if (cancelPosition == LiquidSearchCancelPosition.End) Alignment.CenterEnd
                            else Alignment.CenterStart
                        )
                        .widthIn(min = height)
                        .height(height)
                        .onSizeChanged { size ->
                            if (size.width > 0 && size.width != measuredCancelWidthPx) {
                                measuredCancelWidthPx = size.width
                            }
                        }
                        .then(
                            if (isLiquidQuality) {
                                Modifier.liquidMetaball(
                                    state = metaballState,
                                    key = "searchCancel",
                                    unionId = "searchBarCluster",
                                    alpha = { cancelMetaballAlpha }
                                )
                            } else {
                                Modifier
                            }
                        )
                        .graphicsLayer {
                            if (isLiquidQuality) {
                                alpha = cancelMetaballAlpha
                            } else {
                                alpha = frostedCancelAlpha
                                val sc = 0.88f + 0.12f * frostedCancelAlpha
                                scaleX = sc
                                scaleY = sc
                            }
                        }
                ) {
                    val baseColor = LocalContentColor.current
                    val fadedColor = if (isLiquidQuality) baseColor.copy(alpha = baseColor.alpha * cancelRevealAlpha) else baseColor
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
                        .offset(x = fieldOffsetX)
                        .width(fieldWidth)
                        .height(height)
                        .then(
                            if (isLiquidQuality) {
                                Modifier.liquidMetaball(
                                    state = metaballState,
                                    key = "searchField",
                                    unionId = "searchBarCluster"
                                )
                            } else {
                                Modifier
                            }
                        ),
                    backdrop = backdrop,
                    shape = Capsule(),
                    style = glassStyle,
                    contentColor = scheme.onGlass,
                    accessibility = accessibility,
                    contentAlignment = Alignment.CenterStart,
                    isolateBackdrop = true,
                    scaleObserver = {
                        // Observe animation state so metaball host re-samples bounds every frame
                        if (clampedP < -1f) Unit
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(
                                enabled = enabled,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                focusRequester.requestFocus()
                                onPresentedChange?.invoke(true)
                            }
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Leading magnifying glass icon
                        Canvas(modifier = Modifier.size(16.dp)) {
                            val stroke = 1.8.dp.toPx()
                            val r = size.minDimension * 0.34f
                            val c = Offset(size.width * 0.42f, size.height * 0.42f)
                            val iconColor = if (isFocused) activeTint else scheme.onGlassSecondary
                            drawCircle(
                                color = iconColor,
                                radius = r,
                                center = c,
                                style = Stroke(width = stroke)
                            )
                            drawLine(
                                color = iconColor,
                                start = Offset(c.x + r * 0.72f, c.y + r * 0.72f),
                                end = Offset(size.width * 0.90f, size.height * 0.90f),
                                strokeWidth = stroke,
                                cap = StrokeCap.Round
                            )
                        }

                        // Inline SwiftUI-style Search Tokens
                        if (tokens.isNotEmpty()) {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                tokens.forEach { token ->
                                    val tokenColor = if (token.tint != Color.Unspecified) token.tint else activeTint
                                    val tokenFg = if (tokenColor.luminance() > 0.62f) Color(0xFF0A0A0A) else Color.White
                                    Row(
                                        modifier = Modifier
                                            .clip(Capsule())
                                            .background(tokenColor.copy(alpha = 0.85f))
                                            .clickable(
                                                enabled = enabled && onTokenRemove != null,
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null
                                            ) {
                                                haptics.perform(LiquidHapticSource.SearchBar, LiquidSensoryFeedback.Selection)
                                                onTokenRemove?.invoke(token)
                                            }
                                            .padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = token.label,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = tokenFg,
                                            maxLines = 1,
                        softWrap = false
                                        )
                                        if (onTokenRemove != null) {
                                            Text(
                                                text = "×",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = tokenFg.copy(alpha = 0.8f)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (query.isEmpty() && tokens.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    fontSize = 15.sp,
                                    color = scheme.onGlassSecondary.copy(alpha = 0.72f),
                                    maxLines = 1,
                        softWrap = false
                                )
                            }
                            val searchFieldState = rememberSyncedTextFieldState(query, onQueryChange)
                            BasicTextField(
                                state = searchFieldState,
                                enabled = enabled,
                                lineLimits = TextFieldLineLimits.SingleLine,
                                textStyle = TextStyle(
                                    color = scheme.onGlass,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Normal
                                ),
                                cursorBrush = SolidColor(activeTint),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                onKeyboardAction = {
                                    haptics.perform(LiquidHapticSource.SearchBar, LiquidSensoryFeedback.Impact)
                                    onSubmit?.invoke(searchFieldState.text.toString())
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(focusRequester)
                                    .onFocusChanged { state ->
                                        isFocused = state.isFocused
                                        onFocusChanged?.invoke(state.isFocused)
                                        if (state.isFocused) {
                                            onPresentedChange?.invoke(true)
                                        }
                                    }
                            )
                        }

                        // Trailing clear button OR optional iOS dictation mic
                        if (query.isNotEmpty() && enabled) {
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
                                        indication = null,
                                        onClick = {
                                            haptics.perform(LiquidHapticSource.SearchBar, LiquidSensoryFeedback.Selection)
                                            onQueryChange("")
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.size(8.dp)) {
                                    val stroke = 1.6.dp.toPx()
                                    drawLine(
                                        color = scheme.onGlass,
                                        start = Offset(0f, 0f),
                                        end = Offset(size.width, size.height),
                                        strokeWidth = stroke,
                                        cap = StrokeCap.Round
                                    )
                                    drawLine(
                                        color = scheme.onGlass,
                                        start = Offset(size.width, 0f),
                                        end = Offset(0f, size.height),
                                        strokeWidth = stroke,
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                        } else if (onVoiceClick != null && enabled) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = {
                                            haptics.perform(LiquidHapticSource.SearchBar, LiquidSensoryFeedback.Impact)
                                            onVoiceClick()
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.size(14.dp)) {
                                    val color = scheme.onGlassSecondary
                                    val stroke = 1.5.dp.toPx()
                                    // Mic capsule body
                                    val bodyW = size.width * 0.42f
                                    val bodyH = size.height * 0.56f
                                    drawRoundRect(
                                        color = color,
                                        topLeft = Offset((size.width - bodyW) * 0.5f, size.height * 0.06f),
                                        size = Size(bodyW, bodyH),
                                        cornerRadius = CornerRadius(bodyW * 0.5f, bodyW * 0.5f),
                                        style = Stroke(width = stroke)
                                    )
                                    // Mic cradle arc
                                    drawArc(
                                        color = color,
                                        startAngle = 0f,
                                        sweepAngle = 180f,
                                        useCenter = false,
                                        topLeft = Offset(size.width * 0.16f, size.height * 0.24f),
                                        size = Size(size.width * 0.68f, size.height * 0.54f),
                                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                                    )
                                    // Mic stem
                                    drawLine(
                                        color = color,
                                        start = Offset(size.width * 0.5f, size.height * 0.78f),
                                        end = Offset(size.width * 0.5f, size.height * 0.96f),
                                        strokeWidth = stroke,
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        if (isLiquidQuality) {
            LiquidMetaballContainer(
                state = metaballState,
                backdrop = backdrop,
                modifier = Modifier.fillMaxWidth(),
                content = searchRowContent
            )
        } else {
            Box(
                modifier = Modifier.fillMaxWidth(),
                content = searchRowContent
            )
        }

        // SwiftUI `.searchScopes(_:activation:_:)`
        AnimatedVisibility(
            visible = showScopes,
            enter = fadeIn(spring(stiffness = 380f)) + expandVertically(
                animationSpec = spring(dampingRatio = 0.78f, stiffness = 340f),
                expandFrom = Alignment.Top
            ),
            exit = fadeOut(spring(stiffness = 420f)) + shrinkVertically(
                animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f),
                shrinkTowards = Alignment.Top
            )
        ) {
            LiquidSegmentedControl(
                items = scopes,
                selectedIndex = selectedScopeIndex.coerceIn(0, (scopes.size - 1).coerceAtLeast(0)),
                onSelectedIndexChange = { idx ->
                    haptics.perform(LiquidHapticSource.SearchBar, LiquidSensoryFeedback.Selection)
                    onScopeSelected?.invoke(idx)
                },
                solidSurface = isSolidMode,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // SwiftUI `.searchSuggestions` + `.searchCompletion(_:)` floating Liquid Glass popover
        AnimatedVisibility(
            visible = showSuggestions,
            enter = fadeIn(spring(stiffness = 420f)) +
                expandVertically(
                    animationSpec = spring(dampingRatio = 0.76f, stiffness = 320f),
                    expandFrom = Alignment.Top
                ) +
                scaleIn(
                    initialScale = 0.94f,
                    transformOrigin = TransformOrigin(0.5f, 0f),
                    animationSpec = spring(dampingRatio = 0.74f, stiffness = 320f)
                ),
            exit = fadeOut(spring(stiffness = 460f)) +
                shrinkVertically(
                    animationSpec = spring(dampingRatio = 0.85f, stiffness = 440f),
                    shrinkTowards = Alignment.Top
                ) +
                scaleOut(
                    targetScale = 0.95f,
                    transformOrigin = TransformOrigin(0.5f, 0f),
                    animationSpec = spring(stiffness = 440f)
                )
        ) {
            val suggestionsShape = RoundedRectangle(20.dp)
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                backdrop = backdrop,
                shape = suggestionsShape,
                style = surfaceStyle ?: LiquidGlassDefaults.regular(isDark = isDark, interactive = true),
                contentColor = scheme.onGlass,
                accessibility = accessibility,
                isolateBackdrop = true
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(suggestionsShape)
                ) {
                    suggestions.forEach { suggestion ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(
                                    enabled = enabled,
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    haptics.perform(LiquidHapticSource.SearchBar, LiquidSensoryFeedback.Selection)
                                    if (suggestion.token == null) {
                                        onQueryChange(suggestion.completionText)
                                    }
                                    onSuggestionSelected?.invoke(suggestion)
                                }
                                .liquidInteractivePress(
                                    enabled = enabled,
                                    physics = LiquidButtonDefaults.physics(),
                                    shape = androidx.compose.ui.graphics.RectangleShape
                                )
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = suggestion.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = scheme.onGlass
                                )
                                if (suggestion.subtitle != null) {
                                    Text(
                                        text = suggestion.subtitle,
                                        fontSize = 11.sp,
                                        color = scheme.onGlassSecondary
                                    )
                                }
                            }
                            val suggestionToken = suggestion.token
                            if (suggestionToken != null) {
                                if (suggestionTokenBadge != null) {
                                    suggestionTokenBadge(suggestionToken)
                                } else {
                                    Text(
                                        text = "+ Token",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = activeTint
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
