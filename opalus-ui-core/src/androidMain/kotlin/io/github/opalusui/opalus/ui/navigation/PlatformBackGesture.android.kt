package io.github.opalusui.opalus.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemGestures
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.min

@Composable
internal actual fun rememberPlatformBackGestureMetrics(
    requestedEdgeWidth: Dp,
    layoutDirection: LayoutDirection,
    edgeRestricted: Boolean,
    gestureMode: OpalusGestureMode,
): PlatformBackGestureMetrics {
    val density = LocalDensity.current
    val systemGestures = WindowInsets.systemGestures
    val requestedPx = with(density) { requestedEdgeWidth.toPx() }
    val rtl = layoutDirection == LayoutDirection.Rtl
    val systemLeadingPx = if (rtl) {
        systemGestures.getRight(density, layoutDirection).toFloat()
    } else {
        systemGestures.getLeft(density, layoutDirection).toFloat()
    }
    val systemBottomPx = systemGestures.getBottom(density).toFloat()

    // In Hybrid mode on gesture-nav Android devices, let Predictive Back own the outer OS edge
    // while extending the in-app leading-edge band just inside it so users can still grab the
    // page edge directly without fighting the OS.
    val effectiveLeadingPx = if (edgeRestricted && gestureMode == OpalusGestureMode.Hybrid && systemLeadingPx > 0f) {
        max(requestedPx, systemLeadingPx + with(density) { 24.dp.toPx() })
    } else {
        requestedPx
    }

    val shouldExclude = edgeRestricted && gestureMode == OpalusGestureMode.OpalusOnly
    return PlatformBackGestureMetrics(
        effectiveLeadingEdgePx = effectiveLeadingPx,
        bottomSystemGestureInsetPx = systemBottomPx,
        shouldExcludeLeadingEdge = shouldExclude,
    )
}

internal actual fun Modifier.platformLeadingEdgeGestureExclusion(
    enabled: Boolean,
    edgeWidth: Dp,
    rtl: Boolean,
): Modifier {
    if (!enabled) return this
    return composed {
        val density = LocalDensity.current
        val edgePx = with(density) { edgeWidth.coerceAtLeast(24.dp).toPx() }
        // Android 10+ enforces a 200dp vertical exclusion limit per edge; center the band
        // in the primary thumb zone for the most reliable leading-edge capture.
        val maxBandHeightPx = with(density) { 200.dp.toPx() }
        this.systemGestureExclusion { coordinates ->
            val width = coordinates.size.width.toFloat()
            val height = coordinates.size.height.toFloat()
            if (width <= 0f || height <= 0f) return@systemGestureExclusion Rect.Zero
            val bandHeight = min(height, maxBandHeightPx)
            val top = ((height - bandHeight) * 0.5f).coerceAtLeast(0f)
            val bottom = (top + bandHeight).coerceAtMost(height)
            val strip = min(width, edgePx)
            if (rtl) {
                Rect(left = width - strip, top = top, right = width, bottom = bottom)
            } else {
                Rect(left = 0f, top = top, right = strip, bottom = bottom)
            }
        }
    }
}
