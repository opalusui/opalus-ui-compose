package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.Capsule
import com.kyant.shapes.RoundedRectangle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassStyle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassSurface
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassVariant
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidHapticSource
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidSensoryFeedback
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidBackdrop
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidColorScheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidHapticsController
import io.github.opalusui.opalus.ui.liquid.foundation.liquidSmoothScale
import kotlinx.coroutines.delay

/**
 * Contextual guidance card aligned with SwiftUI TipKit `TipView`.
 * Reuses [LiquidGlassSurface], [LiquidIconButton], and [LiquidButton].
 */
@Composable
fun LiquidTipView(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    icon: (@Composable () -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    actionTitle: String? = null,
    onAction: (() -> Unit)? = null,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    surfaceStyle: LiquidGlassStyle? = null
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current

    AnimatedVisibility(
        visible = visible,
        modifier = modifier.fillMaxWidth(),
        enter = fadeIn(
            animationSpec = spring(dampingRatio = 0.86f, stiffness = 380f)
        ) + scaleIn(
            initialScale = 0.94f,
            transformOrigin = TransformOrigin(0.5f, 0f),
            animationSpec = spring(dampingRatio = 0.82f, stiffness = 360f)
        ) + expandVertically(
            expandFrom = Alignment.Top,
            animationSpec = spring(dampingRatio = 0.84f, stiffness = 340f)
        ),
        exit = fadeOut(
            animationSpec = spring(dampingRatio = 1.0f, stiffness = 460f)
        ) + scaleOut(
            targetScale = 0.94f,
            transformOrigin = TransformOrigin(0.5f, 0f),
            animationSpec = spring(dampingRatio = 1.0f, stiffness = 440f)
        ) + shrinkVertically(
            shrinkTowards = Alignment.Top,
            animationSpec = spring(dampingRatio = 1.0f, stiffness = 420f)
        )
    ) {
        LiquidGlassSurface(
            modifier = Modifier.fillMaxWidth(),
            backdrop = backdrop,
            shape = RoundedRectangle(22.dp),
            style = surfaceStyle ?: LiquidGlassDefaults.frosted(isDark = isDark),
            contentColor = scheme.onGlass,
            accessibility = accessibility,
            contentAlignment = Alignment.TopStart,
            isolateBackdrop = true
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(scheme.accent.copy(alpha = if (!isDark) 0.14f else 0.24f)),
                    contentAlignment = Alignment.Center
                ) {
                    CompositionLocalProvider(LocalContentColor provides scheme.accent) {
                        if (icon != null) icon() else LiquidGlyphLightbulb(size = 19.dp)
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onGlass
                    )
                    Text(
                        text = message,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = scheme.onGlassSecondary
                    )
                    if (actionTitle != null && onAction != null) {
                        LiquidButton(
                            onClick = onAction,
                            style = LiquidButtonStyle.Tinted,
                            size = LiquidButtonSize.Mini,
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Text(actionTitle, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                if (onDismiss != null) {
                    LiquidIconButton(
                        onClick = onDismiss,
                        style = if (surfaceStyle?.variant == LiquidGlassVariant.Solid) {
                            LiquidButtonStyle.Solid
                        } else {
                            LiquidButtonStyle.Glass
                        },
                        size = 26.dp
                    ) {
                        LiquidGlyphClose(size = 12.dp)
                    }
                }
            }
        }
    }
}

/** Semantic tone for [LiquidToast]. */
enum class LiquidToastTone {
    Neutral,
    Info,
    Success,
    Warning,
    Error
}

/**
 * Dynamic-Island-inspired floating glass capsule notification.
 * Reuses [LiquidGlassSurface] and [liquidSmoothScale].
 */
@Composable
fun LiquidToast(
    visible: Boolean,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    tone: LiquidToastTone = LiquidToastTone.Neutral,
    icon: (@Composable () -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    autoDismissMillis: Long? = 2800L,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    surfaceStyle: LiquidGlassStyle? = null
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current
    val haptics = LocalLiquidHapticsController.current
    var wasVisible by remember { mutableStateOf(false) }

    LaunchedEffect(visible, tone) {
        if (visible && !wasVisible) {
            val feedback = when (tone) {
                LiquidToastTone.Success -> LiquidSensoryFeedback.Success
                LiquidToastTone.Warning -> LiquidSensoryFeedback.Warning
                LiquidToastTone.Error -> LiquidSensoryFeedback.Error
                LiquidToastTone.Neutral, LiquidToastTone.Info -> null
            }
            if (feedback != null) {
                haptics.perform(LiquidHapticSource.Toast, feedback)
            }
        }
        wasVisible = visible
    }

    LaunchedEffect(visible, autoDismissMillis) {
        if (visible && autoDismissMillis != null && onDismiss != null) {
            delay(autoDismissMillis)
            onDismiss()
        }
    }

    val revealState = animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = if (visible) {
            spring(dampingRatio = 0.78f, stiffness = 360f, visibilityThreshold = 0.001f)
        } else {
            spring(dampingRatio = 0.96f, stiffness = 460f, visibilityThreshold = 0.001f)
        },
        label = "LiquidToastReveal"
    )

    val isMounted by remember(visible) {
        derivedStateOf { visible || revealState.value > 0.01f }
    }
    if (!isMounted) return
    val toneColor = when (tone) {
        LiquidToastTone.Neutral -> scheme.onGlass
        LiquidToastTone.Info -> scheme.accent
        LiquidToastTone.Success -> scheme.success
        LiquidToastTone.Warning -> Color(0xFFFF9F0A)
        LiquidToastTone.Error -> scheme.destructive
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                val p = revealState.value.coerceIn(0f, 1f)
                alpha = (p / 0.55f).coerceIn(0f, 1f)
                translationY = (1f - p) * -18.dp.toPx()
            }
    ) {
        LiquidGlassSurface(
            modifier = Modifier.widthIn(min = 180.dp, max = 360.dp),
            backdrop = backdrop,
            shape = Capsule(),
            style = surfaceStyle ?: LiquidGlassDefaults.frosted(isDark = isDark),
            contentColor = scheme.onGlass,
            accessibility = accessibility,
            isolateBackdrop = true,
            surfaceModifier = Modifier.graphicsLayer {
                val s = lerp(0.88f, 1f, revealState.value.coerceIn(0f, 1f))
                scaleX = s
                scaleY = s
            }
        ) {
            Row(
                modifier = Modifier
                    .liquidSmoothScale(
                        scaleX = { lerp(0.88f, 1f, revealState.value.coerceIn(0f, 1f)) },
                        scaleY = { lerp(0.88f, 1f, revealState.value.coerceIn(0f, 1f)) }
                    )
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CompositionLocalProvider(LocalContentColor provides toneColor) {
                    if (icon != null) {
                        icon()
                    } else {
                        when (tone) {
                            LiquidToastTone.Neutral, LiquidToastTone.Info -> LiquidGlyphInfo(size = 18.dp, tint = toneColor)
                            LiquidToastTone.Success -> LiquidGlyphCheckCircle(size = 18.dp, tint = toneColor)
                            LiquidToastTone.Warning -> LiquidGlyphWarning(size = 18.dp, tint = toneColor)
                            LiquidToastTone.Error -> LiquidGlyphClose(size = 16.dp, tint = toneColor)
                        }
                    }
                }
                Column {
                    Text(
                        text = title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onGlass
                    )
                    if (!subtitle.isNullOrEmpty()) {
                        Text(
                            text = subtitle,
                            fontSize = 11.sp,
                            color = scheme.onGlassSecondary
                        )
                    }
                }
            }
        }
    }
}

/**
 * Stretchy Liquid Glass pull-to-refresh capsule aligned with SwiftUI `.refreshable`.
 * Reuses [LiquidGlassSurface] and [LiquidProgressView].
 */
@Composable
fun LiquidPullToRefreshIndicator(
    pullProgress: Float,
    isRefreshing: Boolean,
    modifier: Modifier = Modifier,
    backdrop: Backdrop = LocalLiquidBackdrop.current
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current
    val haptics = LocalLiquidHapticsController.current
    var crossedThreshold by remember { mutableStateOf(false) }
    LaunchedEffect(pullProgress, isRefreshing) {
        if (!isRefreshing && pullProgress >= 1f && !crossedThreshold) {
            crossedThreshold = true
            haptics.perform(LiquidHapticSource.PullToRefreshThreshold, LiquidSensoryFeedback.Impact)
        } else if (!isRefreshing && pullProgress < 0.85f) {
            crossedThreshold = false
        }
    }
    val p = pullProgress.coerceIn(0f, 1f)
    val stretchY = if (isRefreshing) 1f else lerp(0.85f, 1.18f, p)
    val stretchX = if (isRefreshing) 1f else lerp(1.1f, 0.92f, p)

    LiquidGlassSurface(
        modifier = modifier
            .graphicsLayer {
                alpha = if (isRefreshing) 1f else p
                scaleX = stretchX
                scaleY = stretchY
            },
        backdrop = backdrop,
        shape = Capsule(),
        style = LiquidGlassDefaults.regular(isDark = isDark),
        contentColor = scheme.onGlass,
        accessibility = accessibility
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isRefreshing) {
                LiquidProgressView(
                    progress = null,
                    style = LiquidProgressStyle.Circular,
                    tint = scheme.accent,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                LiquidGlyphArrowDown(
                    size = 16.dp,
                    tint = scheme.onGlass,
                    modifier = Modifier.graphicsLayer { rotationZ = lerp(0f, 180f, p) }
                )
            }
        }
    }
}
