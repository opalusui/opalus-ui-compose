package io.github.opalusui.opalus.ui.navigation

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
    return PlatformBackGestureMetrics(
        effectiveLeadingEdgePx = with(density) { requestedEdgeWidth.toPx() },
        bottomSystemGestureInsetPx = 0f,
        shouldExcludeLeadingEdge = false,
    )
}

internal actual fun Modifier.platformLeadingEdgeGestureExclusion(
    enabled: Boolean,
    edgeWidth: Dp,
    rtl: Boolean,
): Modifier = this
