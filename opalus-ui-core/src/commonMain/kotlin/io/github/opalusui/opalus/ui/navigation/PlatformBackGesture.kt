package io.github.opalusui.opalus.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection

/**
 * Platform-tuned back-gesture metrics derived from OS navigation conventions.
 *
 * Keeps public APIs unchanged across platforms while respecting Android Predictive Back,
 * iOS screen-edge pan / Home Indicator safe zones, and Desktop/Web pointer expectations.
 */
@Immutable
internal data class PlatformBackGestureMetrics(
    /**
     * Effective leading-edge strip width in pixels for edge-restricted horizontal gestures.
     *
     * - Android (`Hybrid`): when OS edge navigation is active (`systemGestures` leading inset > 0),
     *   extends past the OS strip (`max(requestedPx, systemLeadingPx + 24.dp)`) so Predictive Back
     *   keeps owning the outer OS edge while drags starting just inside the OS strip still trigger
     *   in-app leading-edge swipe.
     * - Android (`OpalusOnly` or 3-button nav) / iOS / Desktop / Web: exact `requestedPx`.
     */
    val effectiveLeadingEdgePx: Float,
    /**
     * Bottom system gesture inset in pixels reserved by the OS (Android gesture nav bar or iOS
     * Home Indicator). Upward dismissal gestures starting inside this strip are ignored so they
     * do not collide with OS home / app-switcher swipes.
     */
    val bottomSystemGestureInsetPx: Float,
    /**
     * Whether the platform should register OS leading-edge gesture exclusion rects (used on
     * Android when [OpalusGestureMode.OpalusOnly] explicitly claims the leading edge).
     */
    val shouldExcludeLeadingEdge: Boolean,
)

@Composable
internal expect fun rememberPlatformBackGestureMetrics(
    requestedEdgeWidth: Dp,
    layoutDirection: LayoutDirection,
    edgeRestricted: Boolean,
    gestureMode: OpalusGestureMode,
): PlatformBackGestureMetrics

internal expect fun Modifier.platformLeadingEdgeGestureExclusion(
    enabled: Boolean,
    edgeWidth: Dp,
    rtl: Boolean,
): Modifier
