package io.github.opalusui.opalus.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemGestures
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection

@Composable
internal actual fun rememberPlatformBackGestureMetrics(
    requestedEdgeWidth: Dp,
    layoutDirection: LayoutDirection,
    edgeRestricted: Boolean,
    gestureMode: OpalusGestureMode,
): PlatformBackGestureMetrics {
    val density = LocalDensity.current
    val requestedPx = with(density) { requestedEdgeWidth.toPx() }
    val systemBottomPx = WindowInsets.systemGestures.getBottom(density).toFloat()
    // iOS gives the full leading edge natively to the app (UIScreenEdgePanGestureRecognizer),
    // so keep the exact requested 20.dp strip while respecting the bottom Home Indicator zone.
    return PlatformBackGestureMetrics(
        effectiveLeadingEdgePx = requestedPx,
        bottomSystemGestureInsetPx = systemBottomPx,
        shouldExcludeLeadingEdge = false,
    )
}

internal actual fun Modifier.platformLeadingEdgeGestureExclusion(
    enabled: Boolean,
    edgeWidth: Dp,
    rtl: Boolean,
): Modifier = this
