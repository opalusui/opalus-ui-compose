package io.github.opalusui.opalus.ui.navigation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.MonotonicFrameClock
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import io.github.opalusui.opalus.ui.animation.OpalusMotionSprings
import io.github.opalusui.opalus.ui.animation.OpalusPageTransition
import io.github.opalusui.opalus.ui.animation.opalusSmoothstep
import io.github.opalusui.opalus.ui.animation.opalusSpring
import kotlin.coroutines.coroutineContext
import kotlin.math.ln
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlinx.coroutines.withContext

internal val OPALUS_SHARED_AXIS_DISTANCE = 36.dp
internal val OPALUS_CONTAINER_FALLBACK_CORNER = 28.dp
internal val OPALUS_CARD_LIFT_CORNER = 28.dp
internal val OPALUS_CARD_LIFT_OFFSET = 56.dp
internal val OPALUS_PUSH_MOVING_CORNER = 26.dp
internal val OPALUS_DESKTOP_VERTICAL_SHIFT = 24.dp
internal const val OPALUS_DEPTH_UNDER_SHIFT = 0.12f
internal const val OPALUS_BOTTOM_UNDER_SHIFT = 0.22f
internal const val OPALUS_NAV_MAX_FRAME_STEP_NANOS = 25_000_000L

/** Critically-damped container-transform morph spring (`480ms`, `visibilityThreshold = 0.0015f`). */
internal val MaterialContainerMorphSpring: AnimationSpec<Float> =
    opalusSpring(durationMillis = 480, bounce = 0.0, visibilityThreshold = 0.0015f)

/** Cancel rebound spring for interactive source-morph swipe-back (`350ms`, critically damped). */
internal val SourceMorphCancelSpring: AnimationSpec<Float> =
    opalusSpring(durationMillis = 350, bounce = 0.0, visibilityThreshold = 0.002f)

private val MaterialContainerFallbackSpring: AnimationSpec<Float> =
    opalusSpring(durationMillis = 480, bounce = 0.0, visibilityThreshold = 0.002f)
private val MaterialFadeEnterSpec: AnimationSpec<Float> =
    tween(durationMillis = 200, easing = LinearEasing)
private val MaterialFadeExitSpec: AnimationSpec<Float> =
    tween(durationMillis = 80, easing = LinearEasing)

internal fun enterSpringFor(transition: OpalusPageTransition): AnimationSpec<Float> =
    transition.customMotion?.enter ?: when (transition.effect) {
    OpalusPageTransition.Effect.DesktopVertical,
    OpalusPageTransition.Effect.DepthPush,
    OpalusPageTransition.Effect.BottomPush,
    OpalusPageTransition.Effect.SoftFocus -> OpalusMotionSprings.Page

    OpalusPageTransition.Effect.CardLift -> OpalusMotionSprings.Present

    OpalusPageTransition.Effect.MaterialSharedAxisX,
    OpalusPageTransition.Effect.MaterialSharedAxisY,
    OpalusPageTransition.Effect.MaterialSharedAxisZ,
    OpalusPageTransition.Effect.MaterialFadeThrough -> OpalusMotionSprings.MaterialSharedAxis

    OpalusPageTransition.Effect.ContainerTransform -> MaterialContainerFallbackSpring

    OpalusPageTransition.Effect.MaterialFade -> MaterialFadeEnterSpec

    else -> if (transition.useSpring) {
        opalusSpring(transition.durationMillis.coerceAtLeast(1), transition.bounce, visibilityThreshold = 0.002f)
    } else {
        tween(transition.durationMillis)
    }
}

internal fun exitSpringFor(transition: OpalusPageTransition): AnimationSpec<Float> =
    transition.customMotion?.exit ?: when (transition.effect) {
    OpalusPageTransition.Effect.DesktopVertical,
    OpalusPageTransition.Effect.DepthPush,
    OpalusPageTransition.Effect.BottomPush,
    OpalusPageTransition.Effect.SoftFocus,
    OpalusPageTransition.Effect.CardLift -> OpalusMotionSprings.Page

    OpalusPageTransition.Effect.MaterialSharedAxisX,
    OpalusPageTransition.Effect.MaterialSharedAxisY,
    OpalusPageTransition.Effect.MaterialSharedAxisZ,
    OpalusPageTransition.Effect.MaterialFadeThrough -> OpalusMotionSprings.MaterialSharedAxis

    OpalusPageTransition.Effect.ContainerTransform -> MaterialContainerFallbackSpring

    OpalusPageTransition.Effect.MaterialFade -> MaterialFadeExitSpec

    else -> if (transition.useSpring) {
        opalusSpring(transition.durationMillis.coerceAtLeast(1), transition.bounce, visibilityThreshold = 0.002f)
    } else {
        tween(transition.durationMillis)
    }
}

/**
 * Protects against extreme single-frame wall-clock spikes without stalling normal 60–120Hz frames.
 */
private class OpalusNavFrameClock(private val source: MonotonicFrameClock) : MonotonicFrameClock {
    private var last = Long.MIN_VALUE
    private var time = 0L
    var elapsedNanos: Long = 0L
        private set

    override suspend fun <R> withFrameNanos(onFrame: (Long) -> R): R = source.withFrameNanos { now ->
        if (last == Long.MIN_VALUE) {
            time = now
            elapsedNanos = 0L
        } else {
            val dt = (now - last).coerceIn(0L, 50_000_000L)
            time += dt
            elapsedNanos += dt
        }
        last = now
        onFrame(time)
    }
}

private class NavWallClockDurationScale(override val scaleFactor: Float) : MotionDurationScale

internal fun AnimationSpec<Float>.estimatedDurationMillis(
    start: Float,
    target: Float,
    initialVelocity: Float = 0f,
): Float {
    val safeVel = if (initialVelocity.isFinite()) initialVelocity else 0f
    val nanos = vectorize(Float.VectorConverter).getDurationNanos(
        initialValue = AnimationVector1D(start),
        targetValue = AnimationVector1D(target),
        initialVelocity = AnimationVector1D(safeVel),
    )
    return (nanos / 1_000_000f).takeIf { it.isFinite() }?.coerceAtLeast(0f) ?: 0f
}

internal suspend fun Animatable<Float, AnimationVector1D>.animateNavWallClock(
    targetValue: Float,
    animationSpec: AnimationSpec<Float>,
    initialVelocity: Float = 0f,
    durationMultiplier: Float = 1f,
    onTimingStart: ((baseDurationMs: Float, effectiveScale: Float) -> Unit)? = null,
    onTimingFrame: ((logicalElapsedMs: Float, effectiveScale: Float) -> Unit)? = null,
    block: (Animatable<Float, AnimationVector1D>.() -> Unit)? = null,
) {
    val safeVel = if (initialVelocity.isFinite()) initialVelocity else 0f
    val mult = if (durationMultiplier.isFinite()) durationMultiplier.coerceAtLeast(0f) else 1f
    val baseScale = coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f
    val effectiveScale = (baseScale * mult).coerceAtLeast(0f)
    val baseDurationMs = animationSpec.estimatedDurationMillis(value, targetValue, safeVel)
    onTimingStart?.invoke(baseDurationMs, effectiveScale)
    if (effectiveScale <= 0f) {
        snapTo(targetValue)
        onTimingFrame?.invoke(baseDurationMs, effectiveScale)
        block?.invoke(this)
        return
    }
    val clock = OpalusNavFrameClock(checkNotNull(coroutineContext[MonotonicFrameClock]))
    val frameBlock: (Animatable<Float, AnimationVector1D>.() -> Unit)? =
        if (onTimingFrame == null && block == null) null else {
            {
                if (onTimingFrame != null) {
                    val logicalElapsedMs = (clock.elapsedNanos / 1_000_000f) / effectiveScale.coerceAtLeast(0.01f)
                    onTimingFrame(logicalElapsedMs, effectiveScale)
                }
                block?.invoke(this)
            }
        }
    withContext(if (mult == 1f) clock else clock + NavWallClockDurationScale(effectiveScale)) {
        animateTo(targetValue, animationSpec, initialVelocity = safeVel, block = frameBlock)
    }
    onTimingFrame?.invoke(baseDurationMs, effectiveScale)
}

internal fun underSequentialAlpha(cover: Float, reverse: Boolean): Float = if (!reverse) {
    1f - opalusSmoothstep(0.04f, 0.35f, cover)
} else {
    opalusSmoothstep(0.35f, 0.68f, 1f - cover)
}

internal fun topSequentialAlpha(p: Float, reverse: Boolean): Float = if (!reverse) {
    opalusSmoothstep(0.35f, 0.68f, p)
} else {
    1f - opalusSmoothstep(0.04f, 0.35f, 1f - p)
}

internal fun underSequentialShift(cover: Float, reverse: Boolean): Float = if (!reverse) {
    opalusSmoothstep(0f, 0.35f, cover)
} else {
    1f - opalusSmoothstep(0.35f, 1f, 1f - cover)
}

internal fun topSequentialShift(p: Float, reverse: Boolean): Float = if (!reverse) {
    1f - opalusSmoothstep(0.35f, 1f, p)
} else {
    opalusSmoothstep(0f, 0.35f, 1f - p)
}

/**
 * Zero-allocation layer transform buffer shared across underlying and incoming slide layers.
 */
internal class OpalusSlideTransformBuf {
    var tx: Float = 0f
    var ty: Float = 0f
    var scale: Float = 1f
    var origin: TransformOrigin = TransformOrigin.Center
    var alpha: Float = 1f
    var contentAlpha: Float = 1f
    var contentScale: Float = 1f
    var blurPx: Float = 0f
    var tl: Float = 0f
    var tr: Float = 0f
    var br: Float = 0f
    var bl: Float = 0f

    fun reset() {
        tx = 0f
        ty = 0f
        scale = 1f
        origin = TransformOrigin.Center
        alpha = 1f
        contentAlpha = 1f
        contentScale = 1f
        blurPx = 0f
        tl = 0f
        tr = 0f
        br = 0f
        bl = 0f
    }

    val hasRoundedCorners: Boolean
        get() = maxOf(tl, tr, br, bl) > 0.5f

    fun setUniformCorners(radius: Float) {
        tl = radius
        tr = radius
        br = radius
        bl = radius
    }

    fun setCorners(topLeft: Float, topRight: Float, bottomRight: Float, bottomLeft: Float) {
        tl = topLeft
        tr = topRight
        br = bottomRight
        bl = bottomLeft
    }
}

internal fun computeUnderSlideTransform(
    aboveTr: OpalusPageTransition,
    rawCover: Float,
    aboveReverse: Boolean,
    size: Size,
    isRtl: Boolean,
    density: Density,
    out: OpalusSlideTransformBuf,
) {
    out.reset()
    val cover = rawCover.coerceIn(0f, 1f)
    if (cover <= 0f) return
    val dir = if (isRtl) 1f else -1f

    when (aboveTr.effect) {
        OpalusPageTransition.Effect.DesktopVertical -> {
            out.alpha = underSequentialAlpha(cover, aboveReverse)
            out.ty = with(density) { OPALUS_DESKTOP_VERTICAL_SHIFT.toPx() } * underSequentialShift(cover, aboveReverse)
        }

        OpalusPageTransition.Effect.IosPush -> {
            out.tx = dir * ZOOM_PUSH_COVERED_TRAVEL * size.width * cover
        }

        OpalusPageTransition.Effect.DepthPush -> {
            out.tx = dir * OPALUS_DEPTH_UNDER_SHIFT * size.width * cover
            out.scale = lerp(1f, 0.93f, cover)
            out.setUniformCorners(with(density) { 22.dp.toPx() } * opalusSmoothstep(0f, 0.35f, cover))
        }

        OpalusPageTransition.Effect.CardLift -> {
            out.scale = lerp(1f, 0.95f, cover)
            out.ty = with(density) { 8.dp.toPx() } * cover
            out.setUniformCorners(with(density) { 18.dp.toPx() } * opalusSmoothstep(0f, 0.35f, cover))
        }

        OpalusPageTransition.Effect.BottomPush -> {
            out.ty = -OPALUS_BOTTOM_UNDER_SHIFT * size.height * cover
            out.scale = lerp(1f, 0.96f, cover)
            out.setUniformCorners(with(density) { 18.dp.toPx() } * opalusSmoothstep(0f, 0.35f, cover))
        }

        OpalusPageTransition.Effect.SoftFocus -> {
            out.blurPx = with(density) { 14.dp.toPx() } * opalusSmoothstep(0f, 0.78f, cover)
        }

        OpalusPageTransition.Effect.MaterialSharedAxisX -> {
            val dist = with(density) { OPALUS_SHARED_AXIS_DISTANCE.toPx() }
            out.tx = dir * dist * opalusSmoothstep(0f, 0.56f, cover)
            out.alpha = if (!aboveReverse) {
                1f - opalusSmoothstep(0.20f, 0.82f, cover)
            } else {
                opalusSmoothstep(0.14f, 0.76f, 1f - cover)
            }
        }

        OpalusPageTransition.Effect.MaterialSharedAxisY -> {
            val dist = with(density) { OPALUS_SHARED_AXIS_DISTANCE.toPx() }
            out.ty = -dist * opalusSmoothstep(0f, 0.56f, cover)
            out.alpha = if (!aboveReverse) {
                1f - opalusSmoothstep(0.20f, 0.82f, cover)
            } else {
                opalusSmoothstep(0.14f, 0.76f, 1f - cover)
            }
        }

        OpalusPageTransition.Effect.MaterialSharedAxisZ -> {
            out.scale = lerp(1f, 1.08f, opalusSmoothstep(0f, 0.56f, cover))
            out.alpha = if (!aboveReverse) {
                1f - opalusSmoothstep(0.20f, 0.82f, cover)
            } else {
                opalusSmoothstep(0.14f, 0.76f, 1f - cover)
            }
        }

        OpalusPageTransition.Effect.MaterialFadeThrough -> {
            out.scale = lerp(1f, 0.96f, opalusSmoothstep(0.04f, 0.56f, cover))
            out.alpha = if (!aboveReverse) {
                1f - opalusSmoothstep(0.20f, 0.82f, cover)
            } else {
                opalusSmoothstep(0.14f, 0.76f, 1f - cover)
            }
        }

        OpalusPageTransition.Effect.ContainerTransform,
        OpalusPageTransition.Effect.MaterialFade -> Unit

        OpalusPageTransition.Effect.Slide -> {
            if (aboveTr.parallax > 0f) {
                when (aboveTr.direction) {
                    io.github.opalusui.opalus.ui.animation.SwipeDirection.Down ->
                        out.ty = -size.height * aboveTr.parallax * cover
                    io.github.opalusui.opalus.ui.animation.SwipeDirection.Up ->
                        out.ty = size.height * aboveTr.parallax * cover
                    else ->
                        out.tx = dir * size.width * aboveTr.parallax * cover
                }
            }
            if (aboveTr.backgroundAlpha < 1f) {
                out.alpha = lerp(1f, aboveTr.backgroundAlpha, cover)
            }
        }

        OpalusPageTransition.Effect.Fade -> {
            out.alpha = 1f - cover
        }

        OpalusPageTransition.Effect.SharedAxis -> {
            out.tx = dir * size.width * 0.15f * cover
            out.alpha = 1f - cover
        }

        else -> Unit
    }
}

internal fun pushOffset(width: Float, progress: Float, sign: Float): Float =
    sign * width * (1f - progress)

internal fun computeOverSlideTransform(
    selfTr: OpalusPageTransition,
    rawProgress: Float,
    selfReverse: Boolean,
    size: Size,
    isRtl: Boolean,
    density: Density,
    out: OpalusSlideTransformBuf,
) {
    out.reset()
    val p = rawProgress.coerceIn(0f, 1f)
    val dir = if (isRtl) -1f else 1f

    when (selfTr.effect) {
        OpalusPageTransition.Effect.DesktopVertical -> {
            out.alpha = topSequentialAlpha(p, selfReverse)
            out.ty = -with(density) { OPALUS_DESKTOP_VERTICAL_SHIFT.toPx() } * topSequentialShift(p, selfReverse)
        }

        OpalusPageTransition.Effect.IosPush -> {
            out.tx = pushOffset(size.width, p, dir)
            if (p < 0.999f) {
                val r = with(density) { selfTr.cornerRadius.toPx() } * (1f - opalusSmoothstep(0.75f, 1f, p))
                if (isRtl) out.setCorners(0f, r, r, 0f) else out.setCorners(r, 0f, 0f, r)
            }
        }

        OpalusPageTransition.Effect.DepthPush -> {
            out.tx = dir * size.width * (1f - p)
            val r = with(density) { OPALUS_PUSH_MOVING_CORNER.toPx() } * (1f - opalusSmoothstep(0.72f, 1f, p))
            out.setUniformCorners(r)
        }

        OpalusPageTransition.Effect.CardLift -> {
            out.scale = lerp(0.92f, 1f, p)
            out.ty = with(density) { OPALUS_CARD_LIFT_OFFSET.toPx() } * (1f - p)
            out.alpha = opalusSmoothstep(0f, 0.12f, p)
            val r = with(density) { OPALUS_CARD_LIFT_CORNER.toPx() } * (1f - opalusSmoothstep(0.45f, 1f, p))
            out.setUniformCorners(r)
        }

        OpalusPageTransition.Effect.BottomPush -> {
            out.ty = pushOffset(size.height, p, 1f)
            val r = with(density) { OPALUS_PUSH_MOVING_CORNER.toPx() } * (1f - opalusSmoothstep(0.76f, 1f, p))
            out.setCorners(r, r, 0f, 0f)
        }

        OpalusPageTransition.Effect.SoftFocus -> {
            out.scale = lerp(1.025f, 1f, p)
            out.alpha = opalusSmoothstep(0.06f, 0.88f, p)
            out.blurPx = if (p >= 0.995f) 0f else with(density) { 12.dp.toPx() } * (1f - opalusSmoothstep(0.14f, 0.92f, p))
        }

        OpalusPageTransition.Effect.MaterialSharedAxisX -> {
            val dist = with(density) { OPALUS_SHARED_AXIS_DISTANCE.toPx() }
            out.tx = dir * dist * (1f - opalusSmoothstep(0.32f, 1f, p))
            out.alpha = if (!selfReverse) {
                opalusSmoothstep(0.14f, 0.76f, p)
            } else {
                1f - opalusSmoothstep(0.20f, 0.82f, 1f - p)
            }
        }

        OpalusPageTransition.Effect.MaterialSharedAxisY -> {
            val dist = with(density) { OPALUS_SHARED_AXIS_DISTANCE.toPx() }
            out.ty = dist * (1f - opalusSmoothstep(0.32f, 1f, p))
            out.alpha = if (!selfReverse) {
                opalusSmoothstep(0.14f, 0.76f, p)
            } else {
                1f - opalusSmoothstep(0.20f, 0.82f, 1f - p)
            }
        }

        OpalusPageTransition.Effect.MaterialSharedAxisZ -> {
            out.scale = lerp(0.90f, 1f, opalusSmoothstep(0.32f, 1f, p))
            out.alpha = if (!selfReverse) {
                opalusSmoothstep(0.14f, 0.76f, p)
            } else {
                1f - opalusSmoothstep(0.20f, 0.82f, 1f - p)
            }
        }

        OpalusPageTransition.Effect.MaterialFadeThrough -> {
            out.scale = lerp(0.92f, 1f, opalusSmoothstep(0.32f, 1f, p))
            out.alpha = if (!selfReverse) {
                opalusSmoothstep(0.14f, 0.76f, p)
            } else {
                1f - opalusSmoothstep(0.20f, 0.82f, 1f - p)
            }
        }

        OpalusPageTransition.Effect.ContainerTransform -> {
            out.scale = lerp(0.86f, 1f, p)
            out.ty = with(density) { 24.dp.toPx() } * (1f - p)
            out.alpha = opalusSmoothstep(0f, 0.14f, p)
            val r = with(density) { OPALUS_CONTAINER_FALLBACK_CORNER.toPx() } * (1f - opalusSmoothstep(0.30f, 1f, p))
            out.setUniformCorners(r)
        }

        OpalusPageTransition.Effect.MaterialFade -> {
            out.alpha = (p / 0.34f).coerceIn(0f, 1f)
            out.contentAlpha = ((p - 0.32f) / 0.43f).coerceIn(0f, 1f)
            val scalePhase = ((p - 0.24f) / 0.76f).coerceIn(0f, 1f)
            val easedScale = 1f - (1f - scalePhase) * (1f - scalePhase)
            out.contentScale = lerp(0.80f, 1f, easedScale)
        }

        OpalusPageTransition.Effect.Slide -> {
            val inv = 1f - p
            when (selfTr.direction) {
                io.github.opalusui.opalus.ui.animation.SwipeDirection.Down -> out.ty = size.height * inv
                io.github.opalusui.opalus.ui.animation.SwipeDirection.Up -> out.ty = -size.height * inv
                else -> out.tx = dir * size.width * inv
            }
            if (selfTr.foregroundAlpha < 1f) {
                out.alpha = selfTr.foregroundAlpha + (1f - selfTr.foregroundAlpha) * p
            }
        }

        OpalusPageTransition.Effect.Fade -> {
            out.alpha = p
        }

        OpalusPageTransition.Effect.Zoom -> {
            out.scale = lerp(0.92f, 1f, p)
            out.alpha = p
        }

        OpalusPageTransition.Effect.SharedAxis -> {
            out.tx = dir * size.width * 0.15f * (1f - p)
            out.alpha = p
        }

        OpalusPageTransition.Effect.None,
        OpalusPageTransition.Effect.IosZoom -> Unit
    }
}

private const val ClampBlurStepRatio = 1.4f
private val LnClampBlurStep = ln(ClampBlurStepRatio)
private const val MaxClampBlurLevel = 11
private val PageClampBlurCache = arrayOfNulls<RenderEffect>(MaxClampBlurLevel + 1)

/**
 * Quantized edge-clamped (`TileMode.Clamp`) blur cache preventing dark edge bleed on full-screen
 * layers and avoiding per-frame `BlurEffect` allocations.
 */
internal fun opalusPageClampBlur(blurPx: Float): RenderEffect? {
    if (blurPx <= 0.6f || !blurPx.isFinite()) return null
    val level = (ln(blurPx) / LnClampBlurStep).roundToInt().coerceIn(0, MaxClampBlurLevel)
    return PageClampBlurCache[level] ?: run {
        val radius = ClampBlurStepRatio.pow(level)
        BlurEffect(radius, radius, TileMode.Clamp).also { PageClampBlurCache[level] = it }
    }
}

internal data class OpalusCardMorphFrame(
    val rect: Rect,
    val cornerRadiusPx: Float,
    val sourceAlpha: Float,
    val pageAlpha: Float,
    val bgMix: Float,
    val scrimDim: Float,
)

/**
 * 3-track (`moveP`, `scaleP`, `clipP`) source-card morph frame with smooth handoff and
 * interactive swipe-back geometry.
 */
internal fun computeCardMorphFrame(
    sourceRect: Rect,
    sourceCornerPx: Float,
    hostSize: Size,
    moveP: Float,
    scaleP: Float,
    clipP: Float,
    backP: Float,
    backDy: Float,
    isRtl: Boolean,
): OpalusCardMorphFrame {
    val mf = moveP.coerceAtMost(1f)
    val sf = scaleP.coerceAtMost(1f)
    val cf = clipP.coerceIn(0f, 1f)
    val left = lerp(sourceRect.left, 0f, mf)
    val top = lerp(sourceRect.top, 0f, mf)
    val w = lerp(sourceRect.width, hostSize.width, sf).coerceAtLeast(1f)
    val h = lerp(sourceRect.height, hostSize.height, cf).coerceAtLeast(1f)
    val base = Rect(left, top, left + w, top + h)

    val g = backP.coerceIn(0f, 1f)
    val rect = if (g == 0f) {
        base
    } else {
        val sc = lerp(1f, 0.86f, g)
        val dir = if (isRtl) -1f else 1f
        val maxDy = hostSize.height * 0.04f
        val dy = (backDy * 0.1f).coerceIn(-maxDy, maxDy) * (g * 4f).coerceAtMost(1f)
        val cx = base.center.x + dir * hostSize.width * 0.03f * g
        val cy = base.center.y + dy
        val hw = base.width * sc * 0.5f
        val hh = base.height * sc * 0.5f
        Rect(cx - hw, cy - hh, cx + hw, cy + hh)
    }

    val fadeP = min(scaleP, moveP).coerceIn(0f, 1f)
    val sourceAlpha = 1f - opalusSmoothstep(0.06f, 0.36f, fadeP)
    val pageAlpha = opalusSmoothstep(0.24f, 0.68f, fadeP)
    val bgMix = opalusSmoothstep(0.10f, 0.50f, fadeP)
    val baseCornerPx = lerp(sourceCornerPx, 0f, cf)
    val cornerPx = lerp(baseCornerPx, sourceCornerPx, opalusSmoothstep(0f, 0.35f, g))
    val scrimDim = (cf * (1f - g) + 0.5f * g).coerceIn(0f, 1f)

    return OpalusCardMorphFrame(
        rect = rect,
        cornerRadiusPx = cornerPx,
        sourceAlpha = sourceAlpha,
        pageAlpha = pageAlpha,
        bgMix = bgMix,
        scrimDim = scrimDim,
    )
}

internal fun resolveNavCanvasColor(
    topTransition: OpalusPageTransition?,
    topHasSource: Boolean,
    themeBackground: Color,
    isDark: Boolean,
): Color {
    if (topTransition == null) return themeBackground
    val recessed = !topHasSource && topTransition.recessesUnderlying
    return if (recessed) {
        androidx.compose.ui.graphics.lerp(themeBackground, Color.Black, if (isDark) 0.42f else 0.14f)
    } else {
        themeBackground
    }
}
