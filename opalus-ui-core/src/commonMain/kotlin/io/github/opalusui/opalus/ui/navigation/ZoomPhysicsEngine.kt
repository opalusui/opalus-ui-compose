package io.github.opalusui.opalus.ui.navigation

import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.util.lerp
import io.github.opalusui.opalus.ui.animation.BackGestureRegion
import io.github.opalusui.opalus.ui.animation.OpalusZoomDismissPhysics
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Physical spring parameters (`mass`, `stiffness`, `damping`) solved analytically per frame.
 */
data class OpalusSpringParams(
    val mass: Double = 1.0,
    val stiffness: Double,
    val damping: Double,
)

internal object OpalusSpringPresets {
    /** Critically-damped zoom push & interrupted push reversal spring (`ω = 19, ζ = 1.0`). */
    val ZoomPush = OpalusSpringParams(mass = 1.0, stiffness = 361.0, damping = 38.0)

    /** Covered page independent scale-return spring (`ω = 15, ζ = 1.0`). */
    val ZoomCoveredReturn = OpalusSpringParams(mass = 1.0, stiffness = 225.0, damping = 30.0)

    /** Gesture tracking spring (`ω ≈ 44.7, ζ ≈ 0.995`). */
    val ZoomTracking = OpalusSpringParams(mass = 1.0, stiffness = 2000.0, damping = 89.0)

    /** Cancelled zoom dismissal rebound spring (`ω = 22, ζ = 0.90`). */
    val ZoomReturn = OpalusSpringParams(mass = 1.0, stiffness = 484.0, damping = 39.6)

    /** Committed zoom dismissal landing & momentum carry spring (`ω = 15, ζ = 0.75`). */
    val ZoomLanding = OpalusSpringParams(mass = 1.0, stiffness = 225.0, damping = 22.5)

    /** iOS push interactive back-swipe release spring (`ω = 22, ζ = 0.85`). */
    val PushRelease = OpalusSpringParams(mass = 1.0, stiffness = 484.0, damping = 37.4)

    fun zoomLandingFor(
        physics: OpalusZoomDismissPhysics,
        speedInWidthsPerSec: Float,
    ): OpalusSpringParams {
        if (speedInWidthsPerSec <= 0f) return ZoomLanding
        val q = 1.0 + physics.landingQuickening * min(speedInWidthsPerSec, physics.maxLandingSpeed)
        return OpalusSpringParams(
            mass = ZoomLanding.mass,
            stiffness = ZoomLanding.stiffness * q * q,
            damping = ZoomLanding.damping * q,
        )
    }
}

/**
 * Analytical closed-form solver for a 1D damped harmonic oscillator (`m * x'' + c * x' + k * x = 0`).
 * Evaluates exact displacement and velocity at any elapsed timestamp across overdamped,
 * critically damped, and underdamped regimes, with finite-value and timeout guards.
 */
internal class OpalusDampedSpringSolver(
    params: OpalusSpringParams,
    start: Double,
    private val target: Double,
    initialVelocity: Double,
    private val distanceTolerance: Double = 0.002,
    private val velocityTolerance: Double = 0.025,
) {
    private val positionCurve: (Double) -> Double
    private val velocityCurve: (Double) -> Double

    init {
        val m = params.mass
        val k = params.stiffness
        val c = params.damping
        val disp0 = start - target
        val vel0 = initialVelocity
        val discriminant = c * c - 4.0 * m * k

        when {
            discriminant > 1e-9 -> {
                val r1 = (-c - sqrt(discriminant)) / (2.0 * m)
                val r2 = (-c + sqrt(discriminant)) / (2.0 * m)
                val c2 = (vel0 - r1 * disp0) / (r2 - r1)
                val c1 = disp0 - c2
                positionCurve = { t -> target + c1 * exp(r1 * t) + c2 * exp(r2 * t) }
                velocityCurve = { t -> c1 * r1 * exp(r1 * t) + c2 * r2 * exp(r2 * t) }
            }
            abs(discriminant) <= 1e-9 -> {
                val r = -c / (2.0 * m)
                val c1 = disp0
                val c2 = vel0 - r * disp0
                positionCurve = { t -> target + (c1 + c2 * t) * exp(r * t) }
                velocityCurve = { t -> (c2 + r * (c1 + c2 * t)) * exp(r * t) }
            }
            else -> {
                val w = sqrt(4.0 * m * k - c * c) / (2.0 * m)
                val r = -c / (2.0 * m)
                val c1 = disp0
                val c2 = (vel0 - r * disp0) / w
                positionCurve = { t -> target + exp(r * t) * (c1 * cos(w * t) + c2 * sin(w * t)) }
                velocityCurve = { t ->
                    exp(r * t) * (
                        (r * c1 + w * c2) * cos(w * t) +
                            (r * c2 - w * c1) * sin(w * t)
                        )
                }
            }
        }
    }

    fun positionAt(timeSeconds: Double): Double = positionCurve(timeSeconds)

    fun velocityAt(timeSeconds: Double): Double = velocityCurve(timeSeconds)

    fun isSettled(timeSeconds: Double): Boolean {
        if (!timeSeconds.isFinite() || timeSeconds >= 8.0) return true
        val pos = positionAt(timeSeconds)
        val vel = velocityAt(timeSeconds)
        if (!pos.isFinite() || !vel.isFinite()) return true
        return abs(pos - target) < distanceTolerance && abs(vel) < velocityTolerance
    }

    /**
     * Computes the unscaled settling duration in seconds where this oscillator remains settled.
     * Runs a coarse scan with multi-sample verification (to avoid stopping on an underdamped
     * zero-crossing) followed by bisection to sub-millisecond accuracy.
     */
    fun estimatedSettlingSeconds(): Double {
        if (isSettled(0.0) && isSettled(0.02) && isSettled(0.05)) return 0.0
        var low = 0.0
        var high = 0.05
        while (high < 8.0) {
            if (isSettled(high) && isSettled(high + 0.02) && isSettled(high + 0.05)) break
            low = high
            high += 0.05
        }
        if (high >= 8.0) return 8.0
        repeat(10) {
            val mid = (low + high) * 0.5
            if (isSettled(mid) && isSettled(mid + 0.02) && isSettled(mid + 0.05)) {
                high = mid
            } else {
                low = mid
            }
        }
        return high
    }
}

/**
 * Scalar spring follower that tracks a live-changing target via per-frame analytical integration,
 * preserving momentum smoothly whenever the target updates mid-gesture.
 */
internal class OpalusSpringFollower(
    initialValue: Double,
    private val tolerance: Double,
) {
    var value: Double = initialValue
    var velocity: Double = 0.0
    var target: Double = initialValue
    var spring: OpalusSpringParams? = null

    val atRest: Boolean
        get() = spring == null ||
            (abs(value - target) < tolerance && abs(velocity) < tolerance * 50.0)

    fun step(dtSeconds: Double) {
        val sp = spring ?: return
        val sim = OpalusDampedSpringSolver(sp, value, target, velocity)
        value = sim.positionAt(dtSeconds)
        velocity = sim.velocityAt(dtSeconds)
    }

    fun settle() {
        value = target
        velocity = 0.0
    }
}

/**
 * Release velocity estimator keyed on pointer event timestamps using iOS-weighted
 * `[0.6, 0.35, 0.05]` interval blending over the last 4 samples, returning zero if the
 * finger has been stationary for longer than 40 ms.
 */
internal class OpalusReleaseVelocity {
    private val moves = ArrayDeque<Pair<Long, Offset>>(MAX_SAMPLES)

    fun reset() {
        moves.clear()
    }

    fun add(timeMs: Long, position: Offset) {
        moves.addLast(timeMs to position)
        while (moves.size > MAX_SAMPLES) {
            moves.removeFirst()
        }
    }

    fun reported(trackerValue: Float, fallbackValue: Float): Float =
        if (abs(trackerValue) > 0.01f) trackerValue else fallbackValue

    fun at(nowMs: Long): Offset {
        if (moves.size < 2 || nowMs - moves.last().first > STOPPED_WINDOW_MS) {
            return Offset.Zero
        }
        var vx = 0.0
        var vy = 0.0
        var wSum = 0.0
        val count = moves.size
        for (i in WEIGHTS.indices) {
            val newer = count - WEIGHTS.size + i
            if (newer < 1) continue
            val (t0, p0) = moves[newer - 1]
            val (t1, p1) = moves[newer]
            val seconds = (t1 - t0) / 1000.0
            if (seconds > 0.0) {
                val w = WEIGHTS[i]
                vx += (p1.x - p0.x) / seconds * w
                vy += (p1.y - p0.y) / seconds * w
                wSum += w
            }
        }
        return if (wSum > 0.0) Offset((vx / wSum).toFloat(), (vy / wSum).toFloat()) else Offset.Zero
    }

    companion object {
        private const val MAX_SAMPLES = 4
        private const val STOPPED_WINDOW_MS = 40L
        private val WEIGHTS = doubleArrayOf(0.6, 0.35, 0.05)
    }
}

/**
 * Interactive dismissal gesture mode driving a Zoom transition.
 */
enum class OpalusZoomGesture {
    Pan,
    BackSwipe,
    Pinch,
}

/**
 * Geometry snapshot for one frame of a Zoom transition in host coordinates.
 */
data class OpalusZoomFrame(
    val rect: Rect,
    val rotationRad: Float,
    val cornerRadiusPx: Float,
    val sourceOpacity: Float,
)

/**
 * Departure frame captured at the exact moment of gesture release or mid-flight interruption.
 */
data class OpalusZoomDeparture(
    val frame: OpalusZoomFrame,
    val progress: Float,
    val toSource: Boolean,
    val velocityPx: Offset = Offset.Zero,
)

/**
 * Ongoing flight to full screen that continues progressing underneath a live gesture.
 */
internal class OpalusZoomFlight(
    val spring: OpalusSpringParams,
    val velocity: Double,
    val frameAt: (Float) -> OpalusZoomFrame,
)

internal data class OpalusZoomReleaseResult(
    val departure: OpalusZoomDeparture,
    val commit: Boolean,
    val rate: Float,
    val speed: Float,
    val restingProgress: Float,
)

internal const val ZOOM_CROSS_FADE_WINDOW = 0.55f
internal const val ZOOM_POP_CROSS_FADE_START = 0.86f
internal const val ZOOM_LANDING_CROSS_FADE_WINDOW = 0.45f
internal const val ZOOM_FALLBACK_INSET = 0.425f
internal const val ZOOM_RETURN_START = 0.02f
internal const val ZOOM_SHADOW_ALPHA = 0.24f
internal const val ZOOM_SHADOW_FADE_WINDOW = 0.10f
internal const val ZOOM_PUSH_COVERED_TRAVEL = 0.30f
internal const val ZOOM_PUSH_COVERED_DIM = 0.10f

data class VirtualZoomAnchor(val x: Float, val y: Float, val scale: Float) {
    init {
        require(x in 0f..1f && y in 0f..1f && scale > 0f && scale <= 1f)
    }

    fun rect(host: Rect): Rect {
        val center = Offset(host.left + host.width * x, host.top + host.height * y)
        val half = Offset(host.width * scale / 2f, host.height * scale / 2f)
        return Rect(center - half, center + half)
    }
}

internal fun zoomFallbackRectFor(screen: Rect): Rect {
    val w = screen.width * (1f - 2f * ZOOM_FALLBACK_INSET)
    val h = screen.height * (1f - 2f * ZOOM_FALLBACK_INSET)
    val cx = screen.center.x
    val cy = screen.center.y
    return Rect(cx - w * 0.5f, cy - h * 0.5f, cx + w * 0.5f, cy + h * 0.5f)
}

internal fun zoomCoveredPageScale(progress: Float, minScale: Float): Float {
    val drop = 1f - minScale
    return 1f - drop * progress.coerceIn(0f, 1f)
}

internal fun zoomVerticalProgress(t: Float, pushing: Boolean): Float {
    val lead = if (pushing) -0.05f else 0.03f
    return (t + lead * sin(PI.toFloat() * t)).coerceIn(0f, 1f)
}

internal fun zoomFlightFrame(
    t: Float,
    source: Rect,
    screen: Rect,
    sourceCornerPx: Float,
    screenCornerPx: Float,
    pushing: Boolean = false,
): OpalusZoomFrame {
    val clamped = t.coerceIn(0f, 1f)
    val ty = zoomVerticalProgress(clamped, pushing = pushing)
    val rect = Rect(
        left = lerp(source.left, screen.left, clamped),
        top = lerp(source.top, screen.top, ty),
        right = lerp(source.right, screen.right, clamped),
        bottom = lerp(source.bottom, screen.bottom, ty),
    )
    val opacity = if (pushing) {
        1f - (clamped / ZOOM_CROSS_FADE_WINDOW).coerceIn(0f, 1f)
    } else {
        ((ZOOM_POP_CROSS_FADE_START - clamped) / ZOOM_CROSS_FADE_WINDOW).coerceIn(0f, 1f)
    }
    return OpalusZoomFrame(
        rect = rect,
        rotationRad = 0f,
        cornerRadiusPx = lerp(sourceCornerPx, screenCornerPx, clamped),
        sourceOpacity = opacity,
    )
}

internal fun zoomDepartureFrame(
    t: Float,
    from: OpalusZoomFrame,
    to: Rect,
    toCornerPx: Float,
    toSource: Boolean,
): OpalusZoomFrame {
    val rect = Rect(
        left = lerp(from.rect.left, to.left, t),
        top = lerp(from.rect.top, to.top, t),
        right = lerp(from.rect.right, to.right, t),
        bottom = lerp(from.rect.bottom, to.bottom, t),
    )
    val radii = if (t <= 1f) {
        lerp(from.cornerRadiusPx, toCornerPx, t)
    } else {
        (toCornerPx * (rect.width / to.width.coerceAtLeast(1f))).coerceAtLeast(0f)
    }
    return OpalusZoomFrame(
        rect = rect,
        rotationRad = from.rotationRad * (1f - min(t, 1f)),
        cornerRadiusPx = radii.coerceAtLeast(0f),
        sourceOpacity = if (toSource) (t / ZOOM_LANDING_CROSS_FADE_WINDOW).coerceIn(0f, 1f) else 0f,
    )
}

internal fun zoomDepartureFrameAt(
    t: Float,
    departure: OpalusZoomDeparture,
    sourceRect: Rect?,
    sourceCornerPx: Float?,
    screen: Rect,
    screenCornerPx: Float,
): OpalusZoomFrame {
    return if (departure.toSource) {
        val u = if (departure.progress <= 0f) 1f else max(0f, 1f - t / departure.progress)
        zoomDepartureFrame(
            t = u,
            from = departure.frame,
            to = sourceRect ?: zoomFallbackRectFor(screen),
            toCornerPx = sourceCornerPx ?: screenCornerPx,
            toSource = true,
        )
    } else {
        val u = if (departure.progress >= 1f) {
            1f
        } else {
            ((t - departure.progress) / (1f - departure.progress)).coerceIn(0f, 1f)
        }
        zoomDepartureFrame(
            t = u,
            from = departure.frame,
            to = screen,
            toCornerPx = screenCornerPx,
            toSource = false,
        )
    }
}

// Only the last part of a landing belongs inside the scroll viewport. Keep the
// full source geometry for scaling and ease the clipped edges independently.
internal fun zoomViewportClip(source: Rect, visible: Rect, host: Rect, progress: Float): Rect? {
    if (progress >= 0.25f || visible.isEmpty || source == visible) return null
    val t = (progress * 4f).coerceIn(0f, 1f)
    val reveal = t * t * (3f - 2f * t)
    return Rect(
        if (visible.left > source.left + 0.5f) lerp(visible.left, host.left, reveal) else host.left,
        if (visible.top > source.top + 0.5f) lerp(visible.top, host.top, reveal) else host.top,
        if (visible.right < source.right - 0.5f) lerp(visible.right, host.right, reveal) else host.right,
        if (visible.bottom < source.bottom - 0.5f) lerp(visible.bottom, host.bottom, reveal) else host.bottom,
    )
}

internal fun zoomAlignedCentreProgress(t: Float, pushing: Boolean): Offset {
    if (pushing) {
        val bump = t * (1f - t)
        return Offset(t - 0.1f * bump, t - 0.25f * bump)
    }
    val behind = min(1f, 1.14f * t)
    return Offset(behind, behind)
}

internal fun zoomAlignedPictureOpacity(t: Float): Float =
    ((0.78f - t) / 0.50f).coerceIn(0f, 1f)

internal fun zoomAlignedLandingScale(source: Rect, alignment: Rect): Float =
    max(source.width / alignment.width, source.height / alignment.height)

internal fun zoomAlignedLandingRect(
    source: Rect,
    alignment: Rect,
    pageSize: Size,
): Rect {
    val scale = zoomAlignedLandingScale(source, alignment)
    val left = source.left - alignment.left * scale
    val top = source.top - alignment.top * scale
    return Rect(left, top, left + pageSize.width * scale, top + pageSize.height * scale)
}

internal fun zoomAlignedPageRect(
    t: Float,
    source: Rect,
    alignment: Rect,
    pageSize: Size,
    from: Rect? = null,
    pushing: Boolean = false,
): Rect {
    val landing = zoomAlignedLandingRect(source, alignment, pageSize)
    val far = from ?: Rect(0f, 0f, pageSize.width, pageSize.height)
    val scale = lerp(landing.width, far.width, t) / pageSize.width.coerceAtLeast(1f)
    val centre = zoomAlignedCentreProgress(t, pushing = pushing)

    fun artIn(page: Rect): Offset {
        val s = page.width / pageSize.width.coerceAtLeast(1f)
        return Offset(
            page.left + alignment.center.x * s,
            page.top + alignment.center.y * s,
        )
    }
    val near = artIn(landing)
    val away = artIn(far)
    val artX = lerp(near.x, away.x, centre.x)
    val artY = lerp(near.y, away.y, centre.y)
    val left = artX - alignment.center.x * scale
    val top = artY - alignment.center.y * scale
    return Rect(left, top, left + pageSize.width * scale, top + pageSize.height * scale)
}

internal fun zoomAlignedPictureRect(
    pageRect: Rect,
    alignment: Rect,
    pageSize: Size,
    sourceSize: Size,
): Rect {
    val scale = pageRect.width / pageSize.width.coerceAtLeast(1f)
    val landing = zoomAlignedLandingScale(
        source = Rect(0f, 0f, sourceSize.width, sourceSize.height),
        alignment = alignment,
    )
    val ratio = if (landing > 0f) scale / landing else scale
    val left = pageRect.left + alignment.left * scale
    val top = pageRect.top + alignment.top * scale
    return Rect(left, top, left + sourceSize.width * ratio, top + sourceSize.height * ratio)
}

internal fun Rect.expandToInclude(other: Rect): Rect = Rect(
    left = min(left, other.left),
    top = min(top, other.top),
    right = max(right, other.right),
    bottom = max(bottom, other.bottom),
)

/**
 * Interactive dismissal session for one Zoom gesture from grab through release.
 *
 * Drives analytical per-frame tracking springs for horizontal offset and two-finger pinch
 * channels while optionally allowing an interrupted push/rebound flight to continue underneath.
 */
internal class OpalusZoomDismissSession(
    val physics: OpalusZoomDismissPhysics,
    initialGesture: OpalusZoomGesture,
    val backGestureRegion: BackGestureRegion,
    initialRestingFrame: OpalusZoomFrame,
    initialRestingProgress: Float,
    val screen: Rect,
    private val sourceCornerPx: Float?,
    private val screenCornerPx: Float,
    grabPoint: Offset,
    private val panDirectionSign: Float = 1f,
    private val flight: OpalusZoomFlight?,
    private val scope: CoroutineScope,
    private val durationScaleProvider: () -> Float,
    private val onPublish: (frame: OpalusZoomFrame, progress: Float) -> Unit,
) {
    var gesture: OpalusZoomGesture = initialGesture
        private set
    var restingFrame: OpalusZoomFrame = initialRestingFrame
        private set
    var restingProgress: Float = initialRestingProgress
        private set
    var currentProgress: Float = initialRestingProgress
        private set

    private val anchor: Offset = grabPoint
    private var travelPixels: Float = 0f
    internal val currentTravelPx: Float get() = travelPixels
    private var pointer: Offset = grabPoint
    private var pointerAtOpen: Offset? = null
    private val horizontal = OpalusSpringFollower(0.0, tolerance = 0.01)
    private val vertical = OpalusSpringFollower(0.0, tolerance = 0.01)

    // Pinch state
    private var pinchDistance0: Float = 1f
    private var pinchAngle0: Float = 0f
    private var pinchFocal0: Offset = Offset.Zero
    private val pinchScale = OpalusSpringFollower(1.0, tolerance = 0.0001)
    private val pinchRotation = OpalusSpringFollower(0.0, tolerance = 0.0001)
    private val pinchShiftX = OpalusSpringFollower(0.0, tolerance = 0.01)
    private val pinchShiftY = OpalusSpringFollower(0.0, tolerance = 0.01)
    private var pinchFingersScale: Float = 1f
    private val pinchSamples = ArrayDeque<Pair<Long, Float>>()

    // Flight & frame loop
    private var flightSimulation: OpalusDampedSpringSolver? = null
    private var flightStartNanos: Long = -1L
    private var lastFrameNanos: Long = -1L
    private var tickerJob: Job? = null
    private var released: Boolean = false

    private val trackingSpring = OpalusSpringPresets.ZoomTracking
    private val returnSpring = OpalusSpringPresets.ZoomReturn

    init {
        if (flight != null && initialRestingProgress < 0.999f) {
            flightSimulation = OpalusDampedSpringSolver(
                params = flight.spring,
                start = initialRestingProgress.toDouble(),
                target = 1.0,
                initialVelocity = flight.velocity,
            )
            ensureTicker()
        }
    }

    val isDragged: Boolean
        get() = travelPixels > 0f || gesture == OpalusZoomGesture.Pinch

    /** Scale threshold below which releasing the current gesture commits dismissal. */
    val activeDismissThresholdScale: Float
        get() = when (gesture) {
            OpalusZoomGesture.Pan -> physics.panDismissThreshold
            OpalusZoomGesture.BackSwipe -> when (backGestureRegion) {
                BackGestureRegion.LeadingEdge -> physics.edgeSwipeDismissThreshold
                BackGestureRegion.Anywhere, BackGestureRegion.HandleOnly -> physics.anywhereSwipeDismissThreshold
            }
            OpalusZoomGesture.Pinch -> physics.pinchDismissThreshold
        }

    /** True once the current live drag has crossed the commit threshold. */
    val isPastDismissThreshold: Boolean
        get() = when (gesture) {
            OpalusZoomGesture.Pinch -> pinchFingersScale < physics.pinchDismissThreshold
            else -> scale < activeDismissThresholdScale
        }

    val scale: Float
        get() = when (gesture) {
            OpalusZoomGesture.Pan -> physics.panScaleFor(travel)
            OpalusZoomGesture.BackSwipe -> physics.backSwipeScaleFor(travel)
            OpalusZoomGesture.Pinch -> pinchScale.value.toFloat()
        }

    private val travel: Float
        get() = when (gesture) {
            OpalusZoomGesture.Pan, OpalusZoomGesture.Pinch ->
                travelPixels / screen.height.coerceAtLeast(1f)
            OpalusZoomGesture.BackSwipe ->
                travelPixels / screen.width.coerceAtLeast(1f)
        }

    private val chases: List<OpalusSpringFollower>
        get() = listOf(horizontal, vertical, pinchScale, pinchRotation, pinchShiftX, pinchShiftY)

    fun dragUpdate(deltaPx: Float) {
        if (released || gesture == OpalusZoomGesture.Pinch) return
        travelPixels = (travelPixels + deltaPx).coerceAtLeast(0f)
        trackHorizontal()
        publish()
    }

    fun pointerMoved(position: Offset) {
        if (released || gesture == OpalusZoomGesture.Pinch) return
        pointer = position
        trackHorizontal()
        publish()
    }

    fun beginPinch(first: Offset, second: Offset, timeMs: Long) {
        if (released) return
        flightSimulation = null
        restingFrame = computeFrame()
        restingProgress = currentProgress
        gesture = OpalusZoomGesture.Pinch
        retarget(horizontal, 0.0, returnSpring)
        retarget(vertical, 0.0, returnSpring)
        val dx = second.x - first.x
        val dy = second.y - first.y
        pinchDistance0 = max(1f, hypot(dx, dy))
        pinchAngle0 = atan2(dy, dx)
        pinchFocal0 = Offset((first.x + second.x) * 0.5f, (first.y + second.y) * 0.5f)
        pinchFingersScale = 1f
        pinchScale.settle()
        pinchRotation.settle()
        pinchShiftX.settle()
        pinchShiftY.settle()
        pinchSamples.clear()
        pinchSamples.addLast(timeMs to pinchDistance0)
        publish()
    }

    fun pinchUpdate(first: Offset, second: Offset, timeMs: Long) {
        if (released || gesture != OpalusZoomGesture.Pinch) return
        val dx = second.x - first.x
        val dy = second.y - first.y
        val distance = max(1f, hypot(dx, dy))
        pinchFingersScale = (distance / pinchDistance0).coerceIn(physics.minimumScale, 1f)
        val focalX = (first.x + second.x) * 0.5f
        val focalY = (first.y + second.y) * 0.5f
        var angleDelta = atan2(dy, dx) - pinchAngle0
        while (angleDelta > PI.toFloat()) angleDelta -= (2.0 * PI).toFloat()
        while (angleDelta < -PI.toFloat()) angleDelta += (2.0 * PI).toFloat()

        retarget(pinchScale, pinchFingersScale.toDouble(), trackingSpring)
        retarget(pinchRotation, angleDelta.toDouble(), trackingSpring)
        retarget(pinchShiftX, (focalX - pinchFocal0.x).toDouble(), trackingSpring)
        retarget(pinchShiftY, (focalY - pinchFocal0.y).toDouble(), trackingSpring)

        pinchSamples.addLast(timeMs to distance)
        while (pinchSamples.size > 2 && timeMs - pinchSamples[1].first > 100L) {
            pinchSamples.removeFirst()
        }
        publish()
    }

    fun pinchReleaseVelocity(): Float {
        if (pinchSamples.size < 2) return 0f
        val (t0, d0) = pinchSamples.first()
        val (t1, d1) = pinchSamples.last()
        val seconds = (t1 - t0) / 1000f
        if (seconds <= 0f) return 0f
        return (d0 - d1) / seconds
    }

    fun end(
        velocityPx: Float,
        crossVelocityPx: Float = 0f,
        isCurrent: Boolean = true,
        isActive: Boolean = true,
    ): OpalusZoomReleaseResult {
        released = true
        flightSimulation = null
        stopTicker()

        val rest = restingFrame.rect
        val commit = if (!isCurrent) {
            !isActive
        } else {
            when (gesture) {
                OpalusZoomGesture.Pan ->
                    physics.panScaleFor(
                        travel + velocityPx * physics.releaseProjectionSeconds / rest.height.coerceAtLeast(1f)
                    ) < physics.panDismissThreshold
                OpalusZoomGesture.BackSwipe -> {
                    val threshold = when (backGestureRegion) {
                        BackGestureRegion.LeadingEdge -> physics.edgeSwipeDismissThreshold
                        BackGestureRegion.Anywhere, BackGestureRegion.HandleOnly -> physics.anywhereSwipeDismissThreshold
                    }
                    physics.backSwipeScaleFor(
                        travel + velocityPx * physics.releaseProjectionSeconds / rest.width.coerceAtLeast(1f)
                    ) < threshold
                }
                OpalusZoomGesture.Pinch ->
                    pinchFingersScale < physics.pinchDismissThreshold
            }
        }

        val frame = computeFrame()
        var releaseProgress = currentProgress
        if (!commit && releaseProgress > 1f - ZOOM_RETURN_START) {
            releaseProgress = 1f - ZOOM_RETURN_START
        }

        val departureVelocity = when (gesture) {
            OpalusZoomGesture.Pan -> Offset(horizontal.velocity.toFloat(), panDirectionSign * velocityPx)
            OpalusZoomGesture.BackSwipe -> Offset(
                horizontal.velocity.toFloat(),
                physics.crossAxisSlopeFor(pointer.y - anchor.y, rest.width) * crossVelocityPx,
            )
            OpalusZoomGesture.Pinch -> Offset.Zero
        }

        val departure = OpalusZoomDeparture(
            frame = frame,
            progress = releaseProgress,
            toSource = commit,
            velocityPx = departureVelocity,
        )

        val towardTarget = if (commit) velocityPx else -velocityPx
        val rate = when (gesture) {
            OpalusZoomGesture.Pan ->
                if (commit) 0f else physics.scaleGain * towardTarget / rest.height.coerceAtLeast(1f)
            OpalusZoomGesture.BackSwipe ->
                physics.scaleGain * towardTarget / rest.width.coerceAtLeast(1f)
            OpalusZoomGesture.Pinch ->
                towardTarget / pinchDistance0.coerceAtLeast(1f)
        }
        val speed = when (gesture) {
            OpalusZoomGesture.Pan -> 0f
            OpalusZoomGesture.BackSwipe ->
                max(0f, towardTarget) / rest.width.coerceAtLeast(1f)
            OpalusZoomGesture.Pinch ->
                max(0f, towardTarget) / 2f / rest.width.coerceAtLeast(1f)
        }

        return OpalusZoomReleaseResult(
            departure = departure,
            commit = commit,
            rate = rate,
            speed = speed,
            restingProgress = restingProgress,
        )
    }

    fun dispose() {
        released = true
        stopTicker()
    }

    private fun trackHorizontal() {
        val open = when (gesture) {
            OpalusZoomGesture.Pan, OpalusZoomGesture.BackSwipe -> travelPixels > 0f
            OpalusZoomGesture.Pinch -> false
        }
        if (!open) {
            if (pointerAtOpen != null) {
                pointerAtOpen = null
                retarget(horizontal, 0.0, returnSpring)
                retarget(vertical, 0.0, returnSpring)
            }
            return
        }
        val origin = pointerAtOpen ?: pointer.also { pointerAtOpen = it }
        val rawDx = pointer.x - origin.x
        if (gesture == OpalusZoomGesture.Pan) {
            val targetX = physics.crossAxisOffsetFor(rawDx, restingFrame.rect.width)
            retarget(horizontal, targetX.toDouble(), trackingSpring)
        } else {
            val rawDy = pointer.y - origin.y
            val targetY = physics.crossAxisOffsetFor(rawDy, restingFrame.rect.width)
            retarget(horizontal, rawDx.toDouble(), trackingSpring)
            retarget(vertical, targetY.toDouble(), trackingSpring)
        }
    }

    private fun retarget(chase: OpalusSpringFollower, target: Double, spring: OpalusSpringParams) {
        chase.target = target
        chase.spring = spring
        if (!chase.atRest) {
            ensureTicker()
        }
    }

    private fun ensureTicker() {
        if (released || tickerJob?.isActive == true) return
        lastFrameNanos = -1L
        tickerJob = scope.launch {
            try {
            while (!released) {
                withFrameNanos { frameNanos ->
                    if (released) return@withFrameNanos
                    val scaleFactor = durationScaleProvider().coerceAtLeast(0.01f).toDouble()
                    val dtSec = if (lastFrameNanos < 0L) {
                        0.0
                    } else {
                        ((frameNanos - lastFrameNanos) / 1_000_000_000.0 / scaleFactor).coerceIn(0.0, 0.05)
                    }
                    lastFrameNanos = frameNanos

                    if (dtSec > 0.0) {
                        for (chase in chases) {
                            if (!chase.atRest) {
                                chase.step(dtSec)
                            }
                        }
                    }

                    val sim = flightSimulation
                    if (sim != null && flight != null) {
                        if (flightStartNanos < 0L) flightStartNanos = frameNanos
                        val elapsedSec = (frameNanos - flightStartNanos) / 1_000_000_000.0 / scaleFactor
                        if (sim.isSettled(elapsedSec)) {
                            flightSimulation = null
                            restingProgress = 1f
                            restingFrame = flight.frameAt(1f)
                        } else {
                            val p = sim.positionAt(elapsedSec).toFloat().coerceIn(0f, 1f)
                            restingProgress = p
                            restingFrame = flight.frameAt(p)
                        }
                    }

                    publish()
                }
                if (flightSimulation == null && chases.all { it.atRest }) {
                    chases.forEach { it.settle() }
                    break
                }
            }
            } finally {
                tickerJob = null
            }
        }
    }

    private fun stopTicker() {
        tickerJob?.cancel()
        tickerJob = null
    }

    private fun computeFrame(): OpalusZoomFrame {
        val rest = restingFrame.rect
        val curScale = scale
        var rotation = restingFrame.rotationRad
        val rect = when (gesture) {
            OpalusZoomGesture.Pinch -> {
                val pivot = pinchFocal0
                val scaledCenter = Offset(
                    pivot.x + (rest.center.x - pivot.x) * curScale,
                    pivot.y + (rest.center.y - pivot.y) * curScale,
                )
                val rot = pinchRotation.value.toFloat()
                val rel = scaledCenter - pivot
                val c = cos(rot)
                val s = sin(rot)
                val spunX = pivot.x + rel.x * c - rel.y * s
                val spunY = pivot.y + rel.x * s + rel.y * c
                val cx = spunX + pinchShiftX.value.toFloat()
                val cy = spunY + pinchShiftY.value.toFloat()
                val w = rest.width * curScale
                val h = rest.height * curScale
                rotation += rot
                Rect(cx - w * 0.5f, cy - h * 0.5f, cx + w * 0.5f, cy + h * 0.5f)
            }
            OpalusZoomGesture.Pan -> physics.dismissedRect(
                restingRect = rest,
                travel = travel,
                horizontalOffset = horizontal.value.toFloat(),
                anchor = anchor,
                panDirectionSign = panDirectionSign,
            )
            OpalusZoomGesture.BackSwipe -> {
                val pivot = anchor
                val scaled = Rect(
                    left = pivot.x + (rest.left - pivot.x) * curScale,
                    top = pivot.y + (rest.top - pivot.y) * curScale,
                    right = pivot.x + (rest.right - pivot.x) * curScale,
                    bottom = pivot.y + (rest.bottom - pivot.y) * curScale,
                )
                scaled.translate(
                    horizontal.value.toFloat(),
                    vertical.value.toFloat(),
                )
            }
        }
        val progress = (restingProgress * curScale).coerceIn(0f, 1f)
        val itemCornerPx = sourceCornerPx ?: (screenCornerPx.takeIf { it > 0f } ?: (restingFrame.rect.width * 0.04f).coerceIn(12f, 28f))
        val threshDrop = (1f - activeDismissThresholdScale).coerceAtLeast(0.05f)
        val preThreshT = ((1f - curScale) / threshDrop).coerceIn(0f, 1f)
        val smoothCornerT = preThreshT * preThreshT * (3f - 2f * preThreshT)
        val baseCornerPx = lerp(itemCornerPx, screenCornerPx, restingProgress)
        val radii = lerp(baseCornerPx, itemCornerPx, smoothCornerT) * (if (curScale < activeDismissThresholdScale) curScale / activeDismissThresholdScale else 1f)
        return OpalusZoomFrame(
            rect = rect,
            rotationRad = rotation,
            cornerRadiusPx = radii.coerceAtLeast(0f),
            sourceOpacity = 0f,
        )
    }

    private fun publish() {
        val progress = (restingProgress * scale).coerceIn(0f, 1f)
        currentProgress = progress
        onPublish(computeFrame(), progress)
    }
}
