package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidColorSchemeDefaults
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.Capsule
import com.kyant.shapes.RoundedRectangle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassOptics
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassStyle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassSurface
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassVariant
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidSensoryFeedback
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidBackdrop
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidColorScheme
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidHapticSource
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidHapticsController
import io.github.opalusui.opalus.ui.surface.Surface
import io.github.opalusui.opalus.ui.surface.SurfaceController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Presentation detent heights aligned with SwiftUI `PresentationDetent`.
 */
enum class LiquidSheetDetent(val minHeight: Dp) {
    /** Compact quarter-height quick action sheet. */
    Compact(180.dp),

    /** Standard `.medium` half-height sheet. */
    Medium(260.dp),

    /** Tall `.large` modal sheet. */
    Large(380.dp)
}

internal val LocalLiquidInSheet = staticCompositionLocalOf { false }

@Composable
internal fun overlayColorScheme(isDark: Boolean?) = when (isDark) {
    null, LiquidTheme.isDark -> LocalLiquidColorScheme.current
    true -> LiquidColorSchemeDefaults.dark()
    false -> LiquidColorSchemeDefaults.light()
}

/**
 * Inline Liquid Glass modal sheet aligned with SwiftUI `.sheet` + `.presentationDetents` on iOS 26/27.
 * Renders inside the host backdrop hierarchy (no detached window) with a top grabber handle,
 * interactive drag-down-to-dismiss rubber-band physics, optional title/dismiss button, and
 * elevated refractive Liquid Glass surface.
 */
@Composable
fun LiquidSheet(
    isPresented: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    detent: LiquidSheetDetent = LiquidSheetDetent.Medium,
    detents: Set<LiquidSheetDetent> = setOf(detent),
    onDetentChange: ((LiquidSheetDetent) -> Unit)? = null,
    showDragIndicator: Boolean = true,
    surfaceStyle: LiquidGlassStyle? = null,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    closeButtonContent: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current
    val haptics = LocalLiquidHapticsController.current
    val scope = rememberCoroutineScope()
    val dragOffsetY = remember { Animatable(0f) }
    val sortedDetents = remember(detents, detent) {
        (detents + detent).sortedBy { it.minHeight }
    }
    var activeDetent by remember(detent) { mutableStateOf(detent) }
    val animatedMinHeight by animateDpAsState(
        targetValue = activeDetent.minHeight,
        animationSpec = spring(dampingRatio = 0.84f, stiffness = 320f),
        label = "LiquidSheetDetentHeight"
    )
    val currentOnDetentChange by rememberUpdatedState(onDetentChange)

    LaunchedEffect(isPresented, detent) {
        if (isPresented) {
            activeDetent = detent
            dragOffsetY.snapTo(0f)
        }
    }

    val sheetStyle = surfaceStyle ?: LiquidGlassDefaults.regular(
        isDark = isDark,
        interactive = true,
        surfaceColor = if (!isDark) Color(0xFFF9F9FB).copy(alpha = 0.84f) else Color(0xFF242426).copy(alpha = 0.84f),
        optics = LiquidGlassOptics(
            blurRadius = 16.dp,
            refractionHeight = 16.dp,
            refractionAmount = 18.dp,
            depthEffect = true,
            chromaticAberration = false,
            highlightAlpha = if (!isDark) 0.56f else 0.36f,
            shadowRadius = 26.dp,
            shadowOffsetY = 8.dp,
            shadowAlpha = if (!isDark) 0.14f else 0.34f,
            innerShadowRadius = 0.dp,
            innerShadowAlpha = 0f,
            borderWidth = 0.5.dp
        )
    )

    val revealState = animateFloatAsState(
        targetValue = if (isPresented) 1f else 0f,
        animationSpec = if (isPresented) {
            spring(dampingRatio = 0.86f, stiffness = 280f, visibilityThreshold = 0.001f)
        } else {
            spring(dampingRatio = 0.98f, stiffness = 380f, visibilityThreshold = 0.001f)
        },
        label = "LiquidSheetReveal"
    )
    val isVisibleState by rememberUpdatedState(isPresented)
    val isMounted by remember { derivedStateOf { isVisibleState || revealState.value > 0.01f } }

    // Read revealState strictly inside graphicsLayer so enter/exit/drag causes zero recompositions.
    if (isMounted) {
        Box(
            modifier = modifier
                .graphicsLayer {
                    val p = revealState.value.coerceIn(0f, 1f)
                    clip = false
                    alpha = (p / 0.70f).coerceIn(0f, 1f)
                    translationY = dragOffsetY.value.coerceAtLeast(-16f) + (1f - p) * 56.dp.toPx()
                }
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            LiquidGlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = animatedMinHeight)
                    .pointerInput(Unit) {
                        detectTapGestures { }
                    }
                    .pointerInput(isPresented, sortedDetents, activeDetent) {
                    detectVerticalDragGestures(
                        onDragEnd = {
                            val currentIdx = sortedDetents.indexOf(activeDetent).coerceAtLeast(0)
                            val canExpand = currentIdx < sortedDetents.lastIndex
                            val canCollapse = currentIdx > 0
                            when {
                                canExpand && dragOffsetY.value < -36.dp.toPx() -> {
                                    val nextDetent = sortedDetents[currentIdx + 1]
                                    activeDetent = nextDetent
                                    haptics.perform(LiquidHapticSource.SheetDismiss, LiquidSensoryFeedback.Selection)
                                    currentOnDetentChange?.invoke(nextDetent)
                                    scope.launch {
                                        dragOffsetY.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = 360f))
                                    }
                                }
                                canCollapse && dragOffsetY.value > 56.dp.toPx() -> {
                                    val prevDetent = sortedDetents[currentIdx - 1]
                                    activeDetent = prevDetent
                                    haptics.perform(LiquidHapticSource.SheetDismiss, LiquidSensoryFeedback.Selection)
                                    currentOnDetentChange?.invoke(prevDetent)
                                    scope.launch {
                                        dragOffsetY.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = 360f))
                                    }
                                }
                                !canCollapse && dragOffsetY.value > 72.dp.toPx() -> {
                                    haptics.perform(LiquidHapticSource.SheetDismiss, LiquidSensoryFeedback.Selection)
                                    onDismissRequest()
                                }
                                else -> {
                                    scope.launch {
                                        dragOffsetY.animateTo(0f, spring(dampingRatio = 0.65f, stiffness = 320f))
                                    }
                                }
                            }
                        },
                        onDragCancel = {
                            scope.launch {
                                dragOffsetY.animateTo(0f, spring(dampingRatio = 0.65f, stiffness = 320f))
                            }
                        },
                        onVerticalDrag = { _, dragAmount ->
                            scope.launch {
                                val canExpand = sortedDetents.indexOf(activeDetent) < sortedDetents.lastIndex
                                val step = if (dragOffsetY.value + dragAmount < 0f && dragAmount < 0f) {
                                    dragAmount * (if (canExpand) 0.65f else 0.25f)
                                } else {
                                    dragAmount
                                }
                                dragOffsetY.snapTo(dragOffsetY.value + step)
                            }
                        }
                    )
                },
            backdrop = backdrop,
            shape = RoundedRectangle(28.dp),
            style = sheetStyle,
            contentColor = scheme.onGlass,
            accessibility = accessibility,
            isolateBackdrop = true
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (showDragIndicator) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(38.dp)
                            .height(4.dp)
                            .clip(Capsule())
                            .background(
                                if (isDark) Color.White.copy(alpha = 0.34f)
                                else Color.Black.copy(alpha = 0.20f)
                            )
                    )
                }

                if (title != null) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(
                            text = title,
                            modifier = Modifier.padding(horizontal = 44.dp),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = scheme.onGlass
                        )
                        LiquidIconButton(
                            onClick = onDismissRequest,
                            modifier = Modifier.align(Alignment.CenterEnd),
                            size = 36.dp
                        ) {
                            if (closeButtonContent != null) {
                                closeButtonContent()
                            } else {
                                Text("×", fontSize = 22.sp)
                            }
                        }
                    }
                }

                CompositionLocalProvider(LocalLiquidInSheet provides true) {
                    content()
                }
            }
        }
        }
    }
}

/**
 * Action descriptor for [LiquidAlert] and [LiquidConfirmationDialog], aligned with SwiftUI `Button(role:)`.
 */
@Immutable
data class LiquidAlertAction(
    val title: String,
    val role: LiquidButtonRole = LiquidButtonRole.Default,
    val prominent: Boolean = false,
    val onClick: () -> Unit
)

/**
 * Floating Liquid Glass alert dialog aligned with SwiftUI `.alert` on iOS 26/27.
 * Renders inline inside the host backdrop with crisp concentric capsule action buttons.
 */
@Composable
fun LiquidAlert(
    isPresented: Boolean,
    onDismissRequest: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    message: String? = null,
    icon: (@Composable () -> Unit)? = null,
    actions: List<LiquidAlertAction> = emptyList(),
    tint: Color = Color.Unspecified,
    surfaceStyle: LiquidGlassStyle? = null,
    backdrop: Backdrop = LocalLiquidBackdrop.current
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current
    val haptics = LocalLiquidHapticsController.current

    val alertStyle = surfaceStyle ?: LiquidGlassDefaults.regular(
        isDark = isDark,
        interactive = true,
        surfaceColor = if (!isDark) Color.White.copy(alpha = 0.86f) else Color(0xFF242426).copy(alpha = 0.84f),
        borderColor = if (!isDark) Color.White.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.16f),
        optics = LiquidGlassOptics(
            blurRadius = 16.dp,
            refractionHeight = 16.dp,
            refractionAmount = 18.dp,
            depthEffect = true,
            chromaticAberration = false,
            highlightAlpha = if (!isDark) 0.50f else 0.28f,
            shadowRadius = 28.dp,
            shadowOffsetY = 10.dp,
            shadowAlpha = if (!isDark) 0.14f else 0.36f,
            innerShadowRadius = 0.dp,
            innerShadowAlpha = 0f,
            borderWidth = 0.5.dp
        )
    )

    val revealState = animateFloatAsState(
        targetValue = if (isPresented) 1f else 0f,
        animationSpec = if (isPresented) {
            spring(dampingRatio = 1.0f, stiffness = 380f, visibilityThreshold = 0.001f)
        } else {
            spring(dampingRatio = 1.0f, stiffness = 460f, visibilityThreshold = 0.001f)
        },
        label = "LiquidAlertReveal"
    )
    val isVisibleState by rememberUpdatedState(isPresented)
    val isMounted by remember { derivedStateOf { isVisibleState || revealState.value > 0.01f } }

    if (isMounted) {
        Box(
            modifier = modifier
                .graphicsLayer {
                    val p = revealState.value.coerceIn(0f, 1f)
                    val alertScale = if (isVisibleState) lerp(1.12f, 1f, p) else lerp(0.95f, 1f, p)
                    clip = false
                    alpha = (p / 0.65f).coerceIn(0f, 1f)
                    scaleX = alertScale
                    scaleY = alertScale
                }
                .padding(32.dp)
        ) {
            LiquidGlassSurface(
                modifier = Modifier
                    .widthIn(min = 276.dp, max = 320.dp)
                    .pointerInput(Unit) {
                        detectTapGestures { }
                    },
                backdrop = backdrop,
            shape = RoundedRectangle(34.dp),
            style = alertStyle,
            contentColor = scheme.onGlass,
            accessibility = accessibility,
            isolateBackdrop = true
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (icon != null) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedRectangle(16.dp))
                            .background(
                                if (!isDark) Color(0xFF787880).copy(alpha = 0.14f)
                                else Color.White.copy(alpha = 0.12f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        CompositionLocalProvider(LocalContentColor provides scheme.onGlass) {
                            icon()
                        }
                    }
                }
                Text(
                    text = title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onGlass,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                if (message != null) {
                    Text(
                        text = message,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = scheme.onGlassSecondary,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                val secondaryButtonColors = LiquidButtonDefaults.colors(
                    isDark = isDark,
                    secondarySurface = if (!isDark) Color(0xFF787880).copy(alpha = 0.14f) else Color.White.copy(alpha = 0.14f)
                )
                val alertButtonDimensions = LiquidButtonDefaults.dimensions(LiquidButtonSize.Large).copy(
                    minHeight = 48.dp
                )
                val alertButtonPhysics = remember {
                    LiquidButtonDefaults.physics(
                        highlightSheenAlpha = 0f,
                        dragDeformationEnabled = false
                    )
                }

                if (actions.size == 2) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        actions.forEach { action ->
                            val isDestructive = action.role == LiquidButtonRole.Destructive
                            val isPrimary = action.prominent || action.role == LiquidButtonRole.Confirm
                            val isProminentDestructive = action.prominent && isDestructive
                            val btnStyle = if (isPrimary || isProminentDestructive) {
                                LiquidButtonStyle.GlassProminent
                            } else {
                                LiquidButtonStyle.Secondary
                            }
                            val actionTint = when {
                                isProminentDestructive -> scheme.destructive
                                isPrimary && tint != Color.Unspecified -> tint
                                isPrimary -> scheme.accent
                                else -> Color.Unspecified
                            }
                            val textColor = when {
                                isPrimary || isProminentDestructive -> Color.Unspecified
                                isDestructive -> scheme.destructive
                                else -> scheme.onGlass
                            }
                            LiquidButton(
                                onClick = {
                                    action.onClick()
                                    onDismissRequest()
                                },
                                style = btnStyle,
                                role = action.role,
                                tint = actionTint,
                                colors = if (isPrimary || isProminentDestructive) {
                                    LiquidButtonDefaults.colors(
                                        isDark = isDark,
                                        accentColor = actionTint
                                    )
                                } else {
                                    secondaryButtonColors
                                },
                                dimensions = alertButtonDimensions,
                                optics = LiquidButtonDefaults.optics(isDark = isDark),
                                physics = alertButtonPhysics,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = action.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = textColor,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        actions.forEach { action ->
                            val isDestructive = action.role == LiquidButtonRole.Destructive
                            val isPrimary = action.prominent || action.role == LiquidButtonRole.Confirm
                            val isProminentDestructive = action.prominent && isDestructive
                            val btnStyle = if (isPrimary || isProminentDestructive) {
                                LiquidButtonStyle.GlassProminent
                            } else {
                                LiquidButtonStyle.Secondary
                            }
                            val actionTint = when {
                                isProminentDestructive -> scheme.destructive
                                isPrimary && tint != Color.Unspecified -> tint
                                isPrimary -> scheme.accent
                                else -> Color.Unspecified
                            }
                            val textColor = when {
                                isPrimary || isProminentDestructive -> Color.Unspecified
                                isDestructive -> scheme.destructive
                                else -> scheme.onGlass
                            }
                            LiquidButton(
                                onClick = {
                                    action.onClick()
                                    onDismissRequest()
                                },
                                style = btnStyle,
                                role = action.role,
                                tint = actionTint,
                                colors = if (isPrimary || isProminentDestructive) {
                                    LiquidButtonDefaults.colors(
                                        isDark = isDark,
                                        accentColor = actionTint
                                    )
                                } else {
                                    secondaryButtonColors
                                },
                                dimensions = alertButtonDimensions,
                                optics = LiquidButtonDefaults.optics(isDark = isDark),
                                physics = alertButtonPhysics,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = action.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = textColor,
                                    maxLines = 1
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

/**
 * Bottom action sheet aligned with SwiftUI `.confirmationDialog` on iOS 26/27.
 * Separates destructive & standard actions from the detached Cancel capsule below.
 */
@Composable
fun LiquidConfirmationDialog(
    isPresented: Boolean,
    onDismissRequest: () -> Unit,
    title: String,
    actions: List<LiquidAlertAction>,
    modifier: Modifier = Modifier,
    message: String? = null,
    cancelTitle: String? = "Cancel",
    surfaceStyle: LiquidGlassStyle? = null,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    cancelContent: (@Composable () -> Unit)? = null
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current
    val haptics = LocalLiquidHapticsController.current
    val dividerColor = if (!isDark) Color.Black.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.12f)

    val revealState = animateFloatAsState(
        targetValue = if (isPresented) 1f else 0f,
        animationSpec = if (isPresented) {
            spring(dampingRatio = 0.86f, stiffness = 300f, visibilityThreshold = 0.001f)
        } else {
            spring(dampingRatio = 0.98f, stiffness = 400f, visibilityThreshold = 0.001f)
        },
        label = "LiquidConfirmReveal"
    )
    val isVisibleState by rememberUpdatedState(isPresented)
    val isMounted by remember { derivedStateOf { isVisibleState || revealState.value > 0.01f } }

    if (isMounted) {
        Box(
            modifier = modifier
                .graphicsLayer {
                    val p = revealState.value.coerceIn(0f, 1f)
                    clip = false
                    alpha = (p / 0.70f).coerceIn(0f, 1f)
                    translationY = (1f - p) * 48.dp.toPx()
                }
                .padding(28.dp)
        ) {
            Column(
                modifier = Modifier.widthIn(min = 276.dp, max = 340.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
            val isSolidOverlay = surfaceStyle?.variant == LiquidGlassVariant.Solid
            val dialogStyle = surfaceStyle ?: LiquidGlassDefaults.regular(
                isDark = isDark,
                interactive = true,
                surfaceColor = if (!isDark) Color.White.copy(alpha = 0.52f) else Color(0xFF1C1C1E).copy(alpha = 0.48f),
                optics = LiquidGlassOptics(
                    blurRadius = 16.dp,
                    refractionHeight = 16.dp,
                    refractionAmount = 18.dp,
                    depthEffect = true,
                    chromaticAberration = false,
                    highlightAlpha = if (!isDark) 0.64f else 0.44f,
                    shadowRadius = 28.dp,
                    shadowOffsetY = 12.dp,
                    shadowAlpha = if (!isDark) 0.16f else 0.38f,
                    innerShadowRadius = 0.dp,
                    innerShadowAlpha = 0f,
                    borderWidth = 0.6.dp
                )
            )
            LiquidGlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectTapGestures { }
                    },
                backdrop = backdrop,
                shape = RoundedRectangle(34.dp),
                style = dialogStyle,
                contentColor = scheme.onGlass,
                accessibility = accessibility,
                isolateBackdrop = true
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onGlass,
                            textAlign = TextAlign.Center
                        )
                        if (message != null) {
                            Text(
                                text = message,
                                fontSize = 13.sp,
                                color = scheme.onGlassSecondary.copy(alpha = 0.80f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    actions.forEach { action ->
                        val isDestructive = action.role == LiquidButtonRole.Destructive
                        val pillFill = when {
                            isDestructive -> scheme.destructive.copy(alpha = if (!isDark) 0.12f else 0.18f)
                            isSolidOverlay -> if (!isDark) Color(0xFFF2F2F7) else Color(0xFF2C2C2E)
                            else -> if (!isDark) Color.Black.copy(alpha = 0.055f) else Color.White.copy(alpha = 0.12f)
                        }
                        val labelColor = if (isDestructive) scheme.destructive else scheme.onGlass
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(Capsule())
                                .background(pillFill)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    haptics.perform(
                                        LiquidHapticSource.DialogAction,
                                        if (isDestructive) LiquidSensoryFeedback.Warning
                                        else LiquidSensoryFeedback.Selection
                                    )
                                    action.onClick()
                                    onDismissRequest()
                                }
                                .liquidInteractivePress(
                                    enabled = true,
                                    physics = LiquidButtonDefaults.physics(
                                        highlightSheenAlpha = 0f,
                                        dragDeformationEnabled = false
                                    ),
                                    shape = Capsule()
                                )
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = action.title,
                                fontSize = 15.sp,
                                fontWeight = if (isDestructive) FontWeight.SemiBold else FontWeight.Medium,
                                color = labelColor,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            if (cancelTitle != null || cancelContent != null) {
                val cancelButtonColors = LiquidButtonDefaults.colors(
                    isDark = isDark,
                    glassSurface = if (isSolidOverlay) {
                        if (!isDark) Color.White else Color(0xFF2C2C2E)
                    } else {
                        if (!isDark) Color.White.copy(alpha = 0.58f) else Color(0xFF2C2C2E).copy(alpha = 0.52f)
                    }
                )
                val cancelButtonOptics = LiquidButtonDefaults.optics(isDark = isDark).copy(
                    blurRadius = 20.dp
                )
                val cancelTextColor = if (!isDark) Color(0xFF1C1C1E).copy(alpha = 0.88f) else Color.White.copy(alpha = 0.90f)

                LiquidButton(
                    onClick = {
                        onDismissRequest()
                    },
                    style = if (isSolidOverlay) LiquidButtonStyle.Solid else LiquidButtonStyle.Glass,
                    role = LiquidButtonRole.Cancel,
                    tint = if (isSolidOverlay) {
                        if (!isDark) Color.White else Color(0xFF2C2C2E)
                    } else {
                        Color.Unspecified
                    },
                    backdrop = backdrop,
                    colors = cancelButtonColors,
                    optics = cancelButtonOptics,
                    physics = LiquidButtonDefaults.physics(
                        highlightSheenAlpha = 0f,
                        dragDeformationEnabled = false
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                ) {
                    if (cancelContent != null) {
                        cancelContent()
                    } else {
                        Text(
                            text = cancelTitle.orEmpty(),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = cancelTextColor
                        )
                    }
                }
            }
        }
        }
    }
}

/**
 * Presents a [LiquidAlert] through Opalus Core's [SurfaceHost] / [SurfaceController] modal overlay system.
 * Returns the clicked action index (or `null` if dismissed by tapping outside).
 */
suspend fun SurfaceController.showLiquidAlert(
    title: String,
    message: String? = null,
    icon: (@Composable () -> Unit)? = null,
    actions: List<LiquidAlertAction>,
    isDark: Boolean? = null,
    tint: Color = Color.Unspecified,
    surfaceStyle: LiquidGlassStyle? = null,
    backdrop: Backdrop? = null
): Int? = show(
    Surface.create<Int> { state ->
        val scope = rememberCoroutineScope()
        // Start false on frame 0 and flip to state.visible on frame 1 so entrance spring animation always plays!
        var shown by remember { mutableStateOf(false) }
        val scrimAlphaState = animateFloatAsState(
            targetValue = if (shown) 0.36f else 0f,
            animationSpec = spring(stiffness = 380f),
            label = "LiquidAlertScrim"
        )
        var isClosing by remember { mutableStateOf(false) }
        fun dismissWith(result: Int?) {
            if (isClosing) return
            isClosing = true
            shown = false
            scope.launch {
                state.hide()
                delay(260)
                state.resolve(result)
                state.close()
            }
        }
        LaunchedEffect(state.visible) {
            if (state.visible) shown = true else dismissWith(null)
        }
        LiquidTheme(
            colorScheme = overlayColorScheme(isDark),
            fontFamily = io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidFontFamily.current,
            backdrop = backdrop,
            prewarmShaders = false,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .drawBehind {
                            val a = scrimAlphaState.value
                            if (a > 0.001f) drawRect(Color.Black.copy(alpha = a))
                        }
                        .pointerInput(Unit) {
                            detectTapGestures { dismissWith(null) }
                        }
                )
                LiquidAlert(
                    isPresented = shown,
                    onDismissRequest = { dismissWith(null) },
                    title = title,
                    message = message,
                    icon = icon,
                    modifier = Modifier.align(Alignment.Center),
                    tint = tint,
                    surfaceStyle = surfaceStyle,
                    actions = actions.mapIndexed { idx, action ->
                        action.copy(onClick = {
                            action.onClick()
                            dismissWith(idx)
                        })
                    }
                )
            }
        }
    }
)

/**
 * Presents a [LiquidConfirmationDialog] through Opalus Core's [SurfaceHost] / [SurfaceController] modal overlay system.
 * Returns the clicked action index (or `null` if cancelled/dismissed).
 */
suspend fun SurfaceController.showLiquidConfirmationDialog(
    title: String,
    actions: List<LiquidAlertAction>,
    message: String? = null,
    cancelTitle: String = "Cancel",
    cancelContent: (@Composable () -> Unit)? = null,
    isDark: Boolean? = null,
    surfaceStyle: LiquidGlassStyle? = null,
    backdrop: Backdrop? = null
): Int? = show(
    Surface.create<Int> { state ->
        val scope = rememberCoroutineScope()
        var shown by remember { mutableStateOf(false) }
        val scrimAlphaState = animateFloatAsState(
            targetValue = if (shown) 0.36f else 0f,
            animationSpec = spring(stiffness = 380f),
            label = "LiquidConfirmScrim"
        )
        var isClosing by remember { mutableStateOf(false) }
        fun dismissWith(result: Int?) {
            if (isClosing) return
            isClosing = true
            shown = false
            scope.launch {
                state.hide()
                delay(260)
                state.resolve(result)
                state.close()
            }
        }
        LaunchedEffect(state.visible) {
            if (state.visible) shown = true else dismissWith(null)
        }
        LiquidTheme(
            colorScheme = overlayColorScheme(isDark),
            fontFamily = io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidFontFamily.current,
            backdrop = backdrop,
            prewarmShaders = false,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .drawBehind {
                            val a = scrimAlphaState.value
                            if (a > 0.001f) drawRect(Color.Black.copy(alpha = a))
                        }
                        .pointerInput(Unit) {
                            detectTapGestures { dismissWith(null) }
                        }
                )
                LiquidConfirmationDialog(
                    isPresented = shown,
                    onDismissRequest = { dismissWith(null) },
                    title = title,
                    message = message,
                    cancelTitle = cancelTitle,
                    cancelContent = cancelContent,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 28.dp),
                    surfaceStyle = surfaceStyle,
                    actions = actions.mapIndexed { idx, action ->
                        action.copy(onClick = {
                            action.onClick()
                            dismissWith(idx)
                        })
                    }
                )
            }
        }
    }
)

/**
 * Presents a [LiquidSheet] through Opalus Core's [SurfaceHost] / [SurfaceController] modal overlay system.
 */
suspend fun SurfaceController.showLiquidSheet(
    title: String? = null,
    detent: LiquidSheetDetent = LiquidSheetDetent.Medium,
    detents: Set<LiquidSheetDetent> = setOf(detent),
    onDetentChange: ((LiquidSheetDetent) -> Unit)? = null,
    showDragIndicator: Boolean = true,
    isDark: Boolean? = null,
    surfaceStyle: LiquidGlassStyle? = null,
    backdrop: Backdrop? = null,
    content: @Composable ColumnScope.(dismiss: () -> Unit) -> Unit
): Unit? = show(
    Surface.create<Unit> { state ->
        val scope = rememberCoroutineScope()
        var shown by remember { mutableStateOf(false) }
        val scrimAlphaState = animateFloatAsState(
            targetValue = if (shown) 0.36f else 0f,
            animationSpec = spring(stiffness = 380f),
            label = "LiquidSheetScrim"
        )
        var isClosing by remember { mutableStateOf(false) }
        fun dismiss() {
            if (isClosing) return
            isClosing = true
            shown = false
            scope.launch {
                state.hide()
                delay(260)
                state.resolve(Unit)
                state.close()
            }
        }
        LaunchedEffect(state.visible) {
            if (state.visible) shown = true else dismiss()
        }
        LiquidTheme(
            colorScheme = overlayColorScheme(isDark),
            fontFamily = io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidFontFamily.current,
            backdrop = backdrop,
            prewarmShaders = false,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .drawBehind {
                            val a = scrimAlphaState.value
                            if (a > 0.001f) drawRect(Color.Black.copy(alpha = a))
                        }
                        .pointerInput(Unit) {
                            detectTapGestures { dismiss() }
                        }
                )
                LiquidSheet(
                    isPresented = shown,
                    onDismissRequest = { dismiss() },
                    title = title,
                    detent = detent,
                    detents = detents,
                    onDetentChange = onDetentChange,
                    showDragIndicator = showDragIndicator,
                    surfaceStyle = surfaceStyle,
                    modifier = Modifier.align(Alignment.BottomCenter).widthIn(max = 520.dp)
                ) {
                    content { dismiss() }
                }
            }
        }
    }
)
