package io.github.opalusui.opalus.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/**
 * Snapshot of a registered matched-transition source card expressed in the host
 * [OpalusTransitionHost]'s local coordinate space.
 */
data class OpalusSourceAnchor(
    val id: Any,
    val boundsInHost: Rect,
    val cornerRadiusPx: Float,
    val containerColor: Color,
    val flightContent: (@Composable () -> Unit)? = null,
) {
    /** Visible intersection with ancestor clips, in the same space as the full source. */
    internal var visibleBoundsInHost: Rect = boundsInHost

    /** Captured GPU snapshot of the source composable when no explicit [flightContent] is provided. */
    internal var sourceLayer: GraphicsLayer? = null
}

internal fun OpalusSourceAnchor.isVisibleIn(viewport: Rect): Boolean =
    !visibleBoundsInHost.intersect(viewport).isEmpty

internal class SourceRecord(
    val id: Any,
    var coordinates: LayoutCoordinates?,
    var pageCoordinatesProvider: (() -> LayoutCoordinates?)?,
    var cornerRadiusPx: Float,
    var containerColor: Color,
    var flightContent: (@Composable () -> Unit)? = null,
    var sourceLayer: GraphicsLayer? = null,
    var lastResolvedRect: Rect? = null,
)

/**
 * Mutable controller provided to a Zoom destination page via [LocalOpalusZoomDestination].
 * Updating [sourceId] lets a paging detail screen dynamically retarget which source card
 * the dismissal lands back onto (analogous to UIKit re-querying the source view on pop).
 */
@Stable
class OpalusZoomDestinationController internal constructor(
    initialSourceId: Any?,
) {
    var sourceId: Any? by mutableStateOf(initialSourceId)
    internal var alignmentRectInPage: Rect? by mutableStateOf(null)
    internal var pageCoordinates: LayoutCoordinates? = null
}

/**
 * CompositionLocal giving a destination inside [OpalusTransitionHost] access to its
 * [OpalusZoomDestinationController] (dynamic landing `sourceId` and aligned artwork rect).
 */
val LocalOpalusZoomDestination = staticCompositionLocalOf<OpalusZoomDestinationController?> { null }

/**
 * Tracks live source-card geometry for matched card-expansion transitions
 * (`IosZoom`, `CardLift`, `ContainerTransform`).
 */
class OpalusTransitionSourceRegistry {
    internal var hostCoordinates: LayoutCoordinates? = null
    private val records = mutableMapOf<Any, SourceRecord>()
    private val hiddenRefCounts = mutableStateMapOf<Any, Int>()
    private val positionVersions = mutableStateMapOf<Any, Int>()

    /** Observable position tick for [id] so in-flight animations re-query live scrolled bounds. */
    internal fun positionVersion(id: Any): Int = positionVersions[id] ?: 0

    internal fun register(
        id: Any,
        coordinates: LayoutCoordinates,
        pageCoordinatesProvider: (() -> LayoutCoordinates?)?,
        cornerRadiusPx: Float,
        containerColor: Color,
        flightContent: (@Composable () -> Unit)? = null,
        sourceLayer: GraphicsLayer? = null,
    ) {
        val existing = records[id]
        val rec = if (existing != null) {
            existing.coordinates = coordinates
            existing.pageCoordinatesProvider = pageCoordinatesProvider
            existing.cornerRadiusPx = cornerRadiusPx
            existing.containerColor = containerColor
            existing.flightContent = flightContent
            existing.sourceLayer = sourceLayer
            existing
        } else {
            SourceRecord(
                id = id,
                coordinates = coordinates,
                pageCoordinatesProvider = pageCoordinatesProvider,
                cornerRadiusPx = cornerRadiusPx,
                containerColor = containerColor,
                flightContent = flightContent,
                sourceLayer = sourceLayer,
            ).also { records[id] = it }
        }
        val pageCoords = pageCoordinatesProvider?.invoke()?.takeIf { it.isAttached }
        val refCoords = pageCoords ?: hostCoordinates?.takeIf { it.isAttached }
        if (refCoords != null && coordinates.isAttached) {
            val rect = runCatching { refCoords.localBoundingBoxOf(coordinates, clipBounds = false) }.getOrNull()
            if (rect != null) {
                val prev = rec.lastResolvedRect
                val moved = prev == null ||
                    abs(prev.left - rect.left) > 0.5f ||
                    abs(prev.top - rect.top) > 0.5f ||
                    abs(prev.right - rect.right) > 0.5f ||
                    abs(prev.bottom - rect.bottom) > 0.5f
                if (moved) {
                    rec.lastResolvedRect = rect
                    positionVersions[id] = (positionVersions[id] ?: 0) + 1
                }
            }
        }
    }

    internal fun unregister(id: Any, coordinates: LayoutCoordinates?) {
        val existing = records[id] ?: return
        if (coordinates == null || existing.coordinates === coordinates) {
            existing.sourceLayer = null
            records.remove(id)
            positionVersions[id] = (positionVersions[id] ?: 0) + 1
        }
    }

    /**
     * Resolves the resting unscaled bounding rect of [id] in page/host coordinates.
     * Measuring against the owning page's coordinates avoids distortion when that page
     * is temporarily scaled down (e.g. `0.914x` under an active Zoom route).
     */
    fun resolveAnchor(id: Any): OpalusSourceAnchor? {
        val record = records[id] ?: return null
        val coords = record.coordinates ?: return null
        if (!coords.isAttached) return null
        val pageCoords = record.pageCoordinatesProvider?.invoke()?.takeIf { it.isAttached }
        val refCoords = pageCoords ?: hostCoordinates?.takeIf { it.isAttached } ?: return null
        val rect = runCatching { refCoords.localBoundingBoxOf(coords, clipBounds = false) }.getOrNull() ?: return null
        if (rect.width <= 1f || rect.height <= 1f) return null
        return OpalusSourceAnchor(
            id = id,
            boundsInHost = rect,
            cornerRadiusPx = record.cornerRadiusPx,
            containerColor = record.containerColor,
            flightContent = record.flightContent,
        ).also { anchor ->
            anchor.visibleBoundsInHost = runCatching {
                refCoords.localBoundingBoxOf(coords, clipBounds = true)
            }.getOrDefault(rect)
            anchor.sourceLayer = record.sourceLayer?.takeIf { !it.isReleased }
        }
    }

    internal fun resolveVisibleAnchor(id: Any): OpalusSourceAnchor? {
        val anchor = resolveAnchor(id) ?: return null
        val host = hostCoordinates?.takeIf { it.isAttached } ?: return null
        val viewport = Rect(0f, 0f, host.size.width.toFloat(), host.size.height.toFloat())
        return anchor.takeIf { it.isVisibleIn(viewport) }
    }

    fun isHidden(id: Any): Boolean = (hiddenRefCounts[id] ?: 0) > 0

    internal fun markHidden(id: Any) {
        hiddenRefCounts[id] = (hiddenRefCounts[id] ?: 0) + 1
    }

    internal fun unmarkHidden(id: Any) {
        val next = (hiddenRefCounts[id] ?: 0) - 1
        if (next <= 0) hiddenRefCounts.remove(id) else hiddenRefCounts[id] = next
    }
}

internal val LocalOpalusSourceRegistry = staticCompositionLocalOf<OpalusTransitionSourceRegistry?> { null }

/**
 * Registers this composable as a matched transition source (analogous to SwiftUI's
 * `.matchedTransitionSource(id:in:)`). When a destination opens with matching metadata
 * via [OpalusTransitionEntry.sourceId], the destination expands
 * smoothly out of this view's bounds and shrinks back into it on dismissal.
 */
fun Modifier.opalusMatchedTransitionSource(
    id: Any,
    cornerRadius: Dp = 16.dp,
    containerColor: Color = Color.Unspecified,
    flightContent: (@Composable () -> Unit)? = null,
): Modifier = composed {
    val registry = LocalOpalusSourceRegistry.current ?: return@composed this
    val dest = LocalOpalusZoomDestination.current
    val cornerPx = with(LocalDensity.current) { cornerRadius.toPx() }
    val captureLayer = if (flightContent == null) rememberGraphicsLayer() else null
    var lastCoords: LayoutCoordinates? = null
    DisposableEffect(registry, id) {
        onDispose {
            registry.unregister(id, lastCoords)
        }
    }
    this
        .onGloballyPositioned { coords ->
            lastCoords = coords
            registry.register(
                id = id,
                coordinates = coords,
                pageCoordinatesProvider = dest?.let { d -> { d.pageCoordinates } },
                cornerRadiusPx = cornerPx,
                containerColor = containerColor,
                flightContent = flightContent,
                sourceLayer = captureLayer,
            )
        }
        .drawWithContent {
            val hidden = registry.isHidden(id)
            if (captureLayer != null && !hidden && !captureLayer.isReleased && size.width > 1f && size.height > 1f) {
                captureLayer.record {
                    this@drawWithContent.drawContent()
                }
                drawLayer(captureLayer)
            } else if (!hidden) {
                drawContent()
            }
        }
}

/**
 * Marks the primary artwork inside a Zoom destination page so the Zoom flight aligns
 * directly to this composable's bounds (analogous to UIKit's `alignmentRectProvider`),
 * avoiding double-exposure when a title or paragraph sits above the artwork.
 */
fun Modifier.opalusZoomAlignmentTarget(): Modifier = composed {
    val dest = LocalOpalusZoomDestination.current ?: return@composed this
    DisposableEffect(dest) {
        onDispose { dest.alignmentRectInPage = null }
    }
    this.onGloballyPositioned { coords ->
        val pageCoords = dest.pageCoordinates
        if (pageCoords != null && pageCoords.isAttached && coords.isAttached) {
            val rect = runCatching { pageCoords.localBoundingBoxOf(coords, clipBounds = false) }.getOrNull()
            if (rect != null && rect.width > 1f && rect.height > 1f) {
                val prev = dest.alignmentRectInPage
                val changed = prev == null ||
                    abs(prev.left - rect.left) > 0.5f ||
                    abs(prev.top - rect.top) > 0.5f ||
                    abs(prev.right - rect.right) > 0.5f ||
                    abs(prev.bottom - rect.bottom) > 0.5f
                if (changed) {
                    dest.alignmentRectInPage = rect
                }
            }
        }
    }
}
