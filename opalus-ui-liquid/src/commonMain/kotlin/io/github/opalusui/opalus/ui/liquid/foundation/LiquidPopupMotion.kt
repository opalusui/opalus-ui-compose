package io.github.opalusui.opalus.ui.liquid.foundation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp as lerpDp
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.E
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sign

/**
 * Multi-spring liquid popup choreography modeled after iOS 26/27 & `feice11/mochi-compose`:
 * - **Tray** expands with a crisp underdamped spring (`dampingRatio = 0.78f, stiffness = 400f`)
 *   and retracts cleanly onto the trigger (`0.88f / 340f`) or softly into its edge (`0.82f / 240f`).
 * - **Corner radius** starts as a capsule/droplet and tightens into the card corner radius on an
 *   independent spring (`dampingRatio = 0.96f, stiffness = 380f`) triggered once expansion passes 38%.
 * - **Content** follows the tray on open (`0.86f / 360f`) and clears in ~100ms on close via a
 *   critically damped settle spring (`1f / 1540f`) so text never squashes awkwardly during collapse.
 * - **Directional impulses** give a subtle liquid dip on open (`peak = 98ms`) and recoil on close
 *   (`peak = 72ms`), preserving velocity when interrupted mid-flight.
 */
object LiquidPopupMotionDefaults {
    internal val TrayOpenSpring = spring<Float>(
        dampingRatio = 0.78f,
        stiffness = 400f,
        visibilityThreshold = 0.001f
    )
    internal val TrayCloseMorphSpring = spring<Float>(
        dampingRatio = 0.88f,
        stiffness = 340f,
        visibilityThreshold = 0.002f
    )
    internal val TrayCloseDetachSpring = spring<Float>(
        dampingRatio = 0.82f,
        stiffness = 240f,
        visibilityThreshold = 0.002f
    )
    internal val OpenEffectsSpring = spring<Float>(
        dampingRatio = 0.86f,
        stiffness = 360f,
        visibilityThreshold = 0.002f
    )
    internal val CornerOpenSpring = spring<Float>(
        dampingRatio = 0.96f,
        stiffness = 380f,
        visibilityThreshold = 0.003f
    )
    internal val QuickContentOutSpring = spring<Float>(
        dampingRatio = 1f,
        stiffness = 1540f,
        visibilityThreshold = 0.005f
    )

    internal const val OpenDipPeakSeconds = 0.098f
    internal const val OpenDipSharpness = 3.3f
    internal const val CloseDipPeakSeconds = 0.072f
    internal const val CloseDipSharpness = 2.4f

    internal val OpenDipSpec = spring<Float>(
        dampingRatio = 1f,
        stiffness = 1f / (OpenDipPeakSeconds * OpenDipPeakSeconds),
        visibilityThreshold = 0.01f
    )
    internal val CloseDipSpec = spring<Float>(
        dampingRatio = 1f,
        stiffness = 1f / (CloseDipPeakSeconds * CloseDipPeakSeconds),
        visibilityThreshold = 0.01f
    )
}

/**
 * Per-frame geometry and handoff values computed by [LiquidPopupMotionState.computeFrame],
 * following `feice11/mochi-compose` (`DropdownGeometry.kt`, `DetachedMorph.kt`).
 */
@Immutable
data class LiquidPopupFrame(
    val platter: Rect,
    val surfaceAlpha: Float,
    val triggerAlpha: Float,
    val triggerScale: Float,
    val reveal: Float,
    val contentScale: Float
)

internal fun liquidSmoothstep(edge0: Float, edge1: Float, x: Float): Float {
    if (edge1 <= edge0) return if (x >= edge1) 1f else 0f
    val t = ((x - edge0) / (edge1 - edge0)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

/**
 * Computes a compact seed rect nestled inside the edge of [anchor] facing [target],
 * matching `anchorEdgeSeed` in `feice11/mochi-compose/basic/menu/DetachedMorph.kt`.
 */
internal fun anchorEdgeSeed(anchor: Rect, target: Rect, density: Float): Rect {
    val s = min(36f * density, min(anchor.width, anchor.height)).coerceAtLeast(1f)
    val half = s * 0.5f
    val dx = target.center.x - anchor.center.x
    val dy = target.center.y - anchor.center.y
    return if (abs(dx) > abs(dy)) {
        val cx = if (dx >= 0f) {
            (anchor.right - half).coerceAtLeast(anchor.center.x)
        } else {
            (anchor.left + half).coerceAtMost(anchor.center.x)
        }
        val cy = target.center.y.coerceIn(
            anchor.top + half,
            max(anchor.top + half, anchor.bottom - half)
        )
        Rect(cx - half, cy - half, cx + half, cy + half)
    } else {
        val cx = target.center.x.coerceIn(
            anchor.left + half,
            max(anchor.left + half, anchor.right - half)
        )
        val cy = if (dy >= 0f) {
            (anchor.bottom - half).coerceAtLeast(anchor.center.y)
        } else {
            (anchor.top + half).coerceAtMost(anchor.center.y)
        }
        Rect(cx - half, cy - half, cx + half, cy + half)
    }
}

@Stable
class LiquidPopupMotionState(initialExpanded: Boolean) {
    private val initial = if (initialExpanded) 1f else 0f

    val spatial = Animatable(initial)
    val effects = Animatable(initial)
    val corners = Animatable(initial)
    val openImpulse = Animatable(0f)
    val closeImpulse = Animatable(0f)
    var isClosing by mutableStateOf(false)

    /** Unclamped tray expansion progress (allows subtle spring overshoot above 1f). */
    val spatialProgress: Float get() = spatial.value

    /** Clamped `0f..1f` settled progress for surface opacity and chrome. */
    val settled: Float get() = spatial.value.coerceIn(0f, 1f)

    /** Content alpha: tracks tray on open, clears rapidly in ~100ms on close. */
    val contentAlpha: Float get() = effects.value.coerceIn(0f, 1f)

    /** Independent capsule-to-card corner interpolation progress (`0f..1f`). */
    val cornerProgress: Float get() = corners.value.coerceIn(0f, 1f)

    /** Liquid dip impulse on open (`0f..1f`). */
    val openingDip: Float
        get() = openImpulse.value.coerceIn(0f, 1f).pow(LiquidPopupMotionDefaults.OpenDipSharpness)

    /** Liquid recoil dip impulse on close (`0f..1f`). */
    val closingDip: Float
        get() = closeImpulse.value.coerceIn(0f, 1f).pow(LiquidPopupMotionDefaults.CloseDipSharpness)

    /** Keeps the popup host mounted until both tray geometry and content fade finish. */
    val isMounted: Boolean get() = spatial.value > 0.006f || effects.value > 0.006f

    /**
     * Computes one frame of popup morph choreography in stage coordinates.
     * - When [morphFromTrigger] is `true`, the platter arcs out directly from [anchor] (horizontal
     *   leads, vertical follows) with a complementary `0..0.28` trigger/surface handoff crossfade.
     * - When [morphFromTrigger] is `false`, the platter grows from an [anchorEdgeSeed] nestled
     *   inside the edge of [anchor] facing [target], keeping the trigger completely stationary.
     */
    fun computeFrame(
        anchor: Rect,
        target: Rect,
        morphFromTrigger: Boolean,
        density: Float
    ): LiquidPopupFrame {
        val pg = spatialProgress.coerceAtLeast(0f)
        val clamped = pg.coerceAtMost(1f)
        val safeDensity = density.coerceAtLeast(1e-3f)
        val startRect = if (morphFromTrigger) anchor else anchorEdgeSeed(anchor, target, safeDensity)

        val dx = target.center.x - startRect.center.x
        val dy = target.center.y - startRect.center.y
        val distX = abs(dx) / safeDensity
        val distY = abs(dy) / safeDensity
        val openDipX = sign(dx) * safeDensity * (min(1f, distX / 30f) * 12f + 0.07f * distX) * openingDip
        val closeDipX = sign(dx) * safeDensity * min(0.14f * distX, 12f) * closingDip
        val openDipY = sign(dy) * safeDensity * (min(1f, distY / 30f) * 14f + 0.08f * distY) * openingDip
        val closeDipY = sign(dy) * safeDensity * min(0.16f * distY, 14f) * closingDip
        val dipX = openDipX + closeDipX
        val dipY = openDipY + closeDipY

        val platter = if (morphFromTrigger) {
            val hp = pg + 0.45f * clamped * (1f - clamped)
            val vp = pg - 0.30f * clamped * (1f - clamped) * (1f - 0.5f * clamped)
            val w = lerp(startRect.width, target.width, hp).coerceAtLeast(1f)
            val h = lerp(startRect.height, target.height, vp).coerceAtLeast(1f)
            val cx = lerp(startRect.center.x, target.center.x, hp) + dipX
            val cy = lerp(startRect.center.y, target.center.y, vp) + dipY
            Rect(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f)
        } else {
            val w = lerp(startRect.width, target.width, pg).coerceAtLeast(1f)
            val h = lerp(startRect.height, target.height, pg).coerceAtLeast(1f)
            val cx = lerp(startRect.center.x, target.center.x, pg) + dipX
            val cy = lerp(startRect.center.y, target.center.y, pg) + dipY
            Rect(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f)
        }

        val scaleW = platter.width / target.width.coerceAtLeast(1f)
        val scaleH = platter.height / target.height.coerceAtLeast(1f)
        val contentScale = (if (isClosing) min(scaleW, scaleH) else scaleW).coerceIn(0.35f, 1.15f)

        val ev = contentAlpha
        val reveal = if (!isClosing) {
            liquidSmoothstep(0.18f, 0.78f, ev)
        } else {
            ev * (1f - liquidSmoothstep(0f, 0.16f, clamped - ev) * (1f - liquidSmoothstep(0.14f, 0.32f, ev)))
        }

        val surfaceAlpha: Float
        val triggerAlpha: Float
        val triggerScale: Float
        if (morphFromTrigger) {
            val handoff = liquidSmoothstep(0f, 0.34f, clamped)
            surfaceAlpha = handoff
            triggerAlpha = 1f - handoff
            triggerScale = lerp(1f, 0.88f, handoff)
        } else {
            surfaceAlpha = liquidSmoothstep(0f, 0.22f, clamped)
            triggerAlpha = 1f
            triggerScale = 1f
        }

        return LiquidPopupFrame(
            platter = platter,
            surfaceAlpha = surfaceAlpha,
            triggerAlpha = triggerAlpha,
            triggerScale = triggerScale,
            reveal = reveal,
            contentScale = contentScale
        )
    }

    fun trayScaleX(minScale: Float = 0.42f): Float =
        lerp(minScale, 1f, spatial.value).coerceAtLeast(0.05f)

    fun trayScaleY(minScale: Float = 0.34f): Float =
        lerp(minScale, 1f, spatial.value).coerceAtLeast(0.05f)

    fun dipOffsetPx(
        density: Float,
        direction: Float,
        maxOpenDipDp: Float = 0f,
        maxCloseDipDp: Float = 0f
    ): Float = direction * density * (maxOpenDipDp * openingDip + maxCloseDipDp * closingDip)

    fun animatedCornerRadius(targetRadius: Dp, capsuleRadius: Dp = 38.dp): Dp =
        lerpDp(capsuleRadius.coerceAtLeast(targetRadius), targetRadius, cornerProgress)
}

@Composable
fun rememberLiquidPopupMotion(
    expanded: Boolean,
    animateOnEnter: Boolean = true,
    morphFromTrigger: Boolean = true,
    animateCorners: Boolean = true
): LiquidPopupMotionState {
    val state = remember {
        LiquidPopupMotionState(initialExpanded = if (animateOnEnter) false else expanded)
    }

    LaunchedEffect(expanded, animateCorners) {
        state.isClosing = !expanded
        val end = if (expanded) 1f else 0f
        val remaining = abs(end - state.spatial.value).coerceAtMost(1f)
        val e = E.toFloat()
        val closeSpatial = if (morphFromTrigger) {
            LiquidPopupMotionDefaults.TrayCloseMorphSpring
        } else {
            LiquidPopupMotionDefaults.TrayCloseDetachSpring
        }

        coroutineScope {
            val impulses = launch {
                launch {
                    val kick = if (expanded) {
                        max(
                            state.openImpulse.velocity,
                            (e / LiquidPopupMotionDefaults.OpenDipPeakSeconds) * remaining * (1f - state.openImpulse.value)
                        )
                    } else {
                        state.openImpulse.velocity
                    }
                    state.openImpulse.animateTo(0f, LiquidPopupMotionDefaults.OpenDipSpec, initialVelocity = kick)
                }
                launch {
                    val kick = if (!expanded) {
                        max(
                            state.closeImpulse.velocity,
                            (e / LiquidPopupMotionDefaults.CloseDipPeakSeconds) * remaining * (1f - state.closeImpulse.value)
                        )
                    } else {
                        state.closeImpulse.velocity
                    }
                    state.closeImpulse.animateTo(0f, LiquidPopupMotionDefaults.CloseDipSpec, initialVelocity = kick)
                }
            }

            if (animateCorners) {
                launch {
                    if (expanded && state.corners.value < 0.01f) {
                        while (state.spatial.value < 0.38f) {
                            withFrameNanos { }
                        }
                    }
                    state.corners.animateTo(
                        targetValue = end,
                        animationSpec = if (expanded) {
                            LiquidPopupMotionDefaults.CornerOpenSpring
                        } else {
                            closeSpatial
                        }
                    )
                }
            }

            launch {
                state.effects.animateTo(
                    targetValue = end,
                    animationSpec = if (expanded) {
                        LiquidPopupMotionDefaults.OpenEffectsSpring
                    } else {
                        LiquidPopupMotionDefaults.QuickContentOutSpring
                    }
                )
            }

            state.spatial.animateTo(
                targetValue = end,
                animationSpec = if (expanded) {
                    LiquidPopupMotionDefaults.TrayOpenSpring
                } else {
                    closeSpatial
                }
            )

            impulses.cancelAndJoin()
            state.openImpulse.snapTo(0f)
            state.closeImpulse.snapTo(0f)
        }
    }

    return state
}
