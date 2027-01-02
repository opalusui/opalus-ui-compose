package io.github.opalusui.opalus.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.MotionDurationScale
import io.github.opalusui.opalus.ui.animation.OpalusMotionCurves
import io.github.opalusui.opalus.ui.animation.OpalusMotionSprings
import io.github.opalusui.opalus.ui.animation.OpalusPageTransition
import kotlin.coroutines.coroutineContext
import kotlin.math.max
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

internal suspend fun <T : Any> runEnterAnimation(
    layer: LayerRecord<T>,
    sourceRegistry: OpalusTransitionSourceRegistry,
    durationScaleProvider: () -> Float,
) {
    val t = layer.transition
    val scale = durationScaleProvider().coerceAtLeast(0f)
    val baseMotionScale = coroutineContext[MotionDurationScale]?.scaleFactor?.coerceAtLeast(0f) ?: 1f
    val effectiveScale = scale * baseMotionScale
    if (effectiveScale <= 0f || t.durationMillis == 0 || t.effect == OpalusPageTransition.Effect.None) {
        layer.beginAnimationTiming(layer.progress.value, 0f, effectiveScale)
        layer.zoomFlightValue = 1f
        layer.zoomFlightVelocity = 0f
        layer.progress.snapTo(1f)
        layer.morphMove.snapTo(1f)
        layer.morphClip.snapTo(1f)
        layer.morphBack.snapTo(0f)
        layer.coveredRecede.snapTo(1f)
        layer.finishAnimationTiming()
        if (!t.shouldHideSource) {
            layer.hiddenSourceId?.let { sourceRegistry.unmarkHidden(it) }
            layer.hiddenSourceId = null
        }
        return
    }
    if (t.effect == OpalusPageTransition.Effect.IosZoom) {
        val start = layer.zoomFlightValue.toDouble().coerceIn(0.0, 1.0)
        val grab = layer.zoomGrab
        val sim = OpalusDampedSpringSolver(
            params = OpalusSpringPresets.ZoomPush,
            start = start,
            target = 1.0,
            initialVelocity = layer.zoomFlightVelocity.toDouble(),
        )
        val baseDurationMs = (sim.estimatedSettlingSeconds() * 1000.0).toFloat()
        layer.beginAnimationTiming(start.toFloat(), baseDurationMs, effectiveScale)
        layer.isZoomPushing = true
        var lastNanos = -1L
        var elapsedSec = 0.0
        var frameIdx = 0
        try {
            while (true) {
                var done = false
                var curVal = 1f
                withFrameNanos { nanos ->
                    val s = (durationScaleProvider().coerceAtLeast(0.01f) * baseMotionScale.coerceAtLeast(0.01f)).toDouble()
                    if (lastNanos >= 0L) {
                        val maxStep = if (frameIdx <= 2) 0.025 else 0.100
                        val dt = ((nanos - lastNanos) / 1_000_000_000.0).coerceIn(0.0, maxStep)
                        elapsedSec += dt / s
                    }
                    lastNanos = nanos
                    frameIdx++
                    val x = sim.positionAt(elapsedSec)
                    val dx = sim.velocityAt(elapsedSec)
                    curVal = x.toFloat().coerceIn(0f, 1f)
                    layer.zoomFlightValue = curVal
                    layer.zoomFlightVelocity = dx.toFloat()
                    layer.updateAnimationTiming((elapsedSec * 1000.0).toFloat(), s.toFloat())
                    done = sim.isSettled(elapsedSec)
                }
                layer.progress.snapTo(curVal)
                if (!layer.coveredGestureHeld) {
                    layer.coveredRecede.snapTo(grab?.interpolate(curVal, grab.covered) ?: curVal)
                    if (grab != null) layer.fallbackAlpha = grab.interpolate(curVal, grab.alpha)
                }
                if (done) break
            }
            layer.zoomFlightValue = 1f
            layer.zoomFlightVelocity = 0f
            layer.progress.snapTo(1f)
            layer.finishAnimationTiming()
            if (!layer.coveredGestureHeld) {
                layer.coveredRecede.snapTo(1f)
            }
        } finally {
            layer.isZoomPushing = false
        }
        if (!layer.isExiting && !t.shouldHideSource) {
            layer.hiddenSourceId?.let { sourceRegistry.unmarkHidden(it) }
            layer.hiddenSourceId = null
        }
        return
    }

    // 3-track source-card morph open (`CardLift` / `ContainerTransform`)
    if (layer.capturedAnchor != null &&
        (t.effect == OpalusPageTransition.Effect.CardLift || t.effect == OpalusPageTransition.Effect.ContainerTransform)
    ) {
        val isMaterial = t.effect == OpalusPageTransition.Effect.ContainerTransform
        val scaleSpec = if (isMaterial) MaterialContainerMorphSpring else OpalusMotionSprings.Present
        val moveSpec = if (isMaterial) MaterialContainerMorphSpring else OpalusMotionSprings.Present
        val clipSpec = if (isMaterial) MaterialContainerMorphSpring else OpalusMotionSprings.Page
        val maxBaseDurationMs = max(
            scaleSpec.estimatedDurationMillis(layer.progress.value, 1f),
            max(
                moveSpec.estimatedDurationMillis(layer.morphMove.value, 1f),
                clipSpec.estimatedDurationMillis(layer.morphClip.value, 1f),
            ),
        )
        layer.beginAnimationTiming(layer.progress.value, maxBaseDurationMs, effectiveScale)
        coroutineScope {
            if (layer.morphBack.value != 0f) {
                launch { layer.morphBack.animateNavWallClock(0f, SourceMorphCancelSpring, durationMultiplier = scale) }
            }
            launch { layer.morphMove.animateNavWallClock(1f, moveSpec, durationMultiplier = scale) }
            launch { layer.morphClip.animateNavWallClock(1f, clipSpec, durationMultiplier = scale) }
            layer.progress.animateNavWallClock(
                targetValue = 1f,
                animationSpec = scaleSpec,
                durationMultiplier = scale,
                onTimingFrame = { logicalElapsedMs, effScale ->
                    layer.updateAnimationTiming(logicalElapsedMs, effScale)
                },
            )
        }
        layer.finishAnimationTiming()
        if (!layer.isExiting && !t.shouldHideSource) {
            layer.hiddenSourceId?.let { sourceRegistry.unmarkHidden(it) }
            layer.hiddenSourceId = null
        }
        return
    }

    val startProg = layer.progress.value
    if (t.effect == OpalusPageTransition.Effect.IosPush) {
        layer.progress.animateNavWallClock(
            targetValue = 1f,
            animationSpec = tween(t.durationMillis, easing = OpalusMotionCurves.IosPush),
            durationMultiplier = scale,
            onTimingStart = { baseMs, effScale -> layer.beginAnimationTiming(startProg, baseMs, effScale) },
            onTimingFrame = { logicalElapsedMs, effScale -> layer.updateAnimationTiming(logicalElapsedMs, effScale) },
        )
    } else {
        layer.progress.animateNavWallClock(
            targetValue = 1f,
            animationSpec = enterSpringFor(t),
            durationMultiplier = scale,
            onTimingStart = { baseMs, effScale -> layer.beginAnimationTiming(startProg, baseMs, effScale) },
            onTimingFrame = { logicalElapsedMs, effScale -> layer.updateAnimationTiming(logicalElapsedMs, effScale) },
        )
    }
    layer.finishAnimationTiming()
    if (!layer.isExiting && !t.shouldHideSource) {
        layer.hiddenSourceId?.let { sourceRegistry.unmarkHidden(it) }
        layer.hiddenSourceId = null
    }
}

// Position follows the spring; opacity must not inherit its long settling tail.
internal fun fallbackFade(seconds: Double, durationMillis: Int): Float =
    (1.0 - seconds * 1000.0 / durationMillis.coerceAtLeast(1)).toFloat().coerceIn(0f, 1f)

internal suspend fun <T : Any> runExitAnimation(
    layer: LayerRecord<T>,
    sourceRegistry: OpalusTransitionSourceRegistry,
    durationScaleProvider: () -> Float,
) {
    val t = layer.transition
    val scale = durationScaleProvider().coerceAtLeast(0f)
    val baseMotionScale = coroutineContext[MotionDurationScale]?.scaleFactor?.coerceAtLeast(0f) ?: 1f
    val effectiveScale = scale * baseMotionScale
    if (effectiveScale <= 0f || t.durationMillis == 0 || t.effect == OpalusPageTransition.Effect.None) {
        layer.beginAnimationTiming(layer.progress.value, 0f, effectiveScale)
        layer.zoomFlightValue = 0f
        layer.zoomFlightVelocity = 0f
        layer.progress.snapTo(0f)
        layer.morphMove.snapTo(0f)
        layer.morphClip.snapTo(0f)
        layer.morphBack.snapTo(0f)
        layer.coveredRecede.snapTo(0f)
        layer.finishAnimationTiming()
        return
    }
    if (t.effect == OpalusPageTransition.Effect.IosZoom) {
        val start = layer.zoomFlightValue.toDouble().coerceIn(0.0, 1.0)
        val initialAlpha = if (layer.zoomGrab != null) layer.fallbackAlpha else start.toFloat()
        layer.fallbackAlpha = initialAlpha
        val startRecede = layer.coveredRecede.value.toDouble().coerceIn(0.0, 1.0)
        val spring = if (layer.zoomDeparture?.toSource == true || (layer.zoomGrab != null && layer.capturedAnchor != null)) {
            OpalusSpringPresets.zoomLandingFor(t.zoomOptions.dismissPhysics, 0f)
        } else OpalusSpringPresets.ZoomPush
        val cardSim = OpalusDampedSpringSolver(spring, start, 0.0, 0.0)
        val covSim = OpalusDampedSpringSolver(OpalusSpringPresets.ZoomCoveredReturn, startRecede, 0.0, 0.0)
        val cardSettlingSec = cardSim.estimatedSettlingSeconds()
        val fallbackSec = if (layer.capturedAnchor == null) t.durationMillis / 1000.0 else 0.0
        val baseDurationMs = (max(cardSettlingSec, fallbackSec) * 1000.0).toFloat()
        layer.beginAnimationTiming(start.toFloat(), baseDurationMs, effectiveScale)
        var startNanos = -1L
        var cardDone = false
        while (true) {
            var covDone = false
            var curCard = 0f
            var curCov = 0f
            withFrameNanos { nanos ->
                val s = (durationScaleProvider().coerceAtLeast(0.01f) * baseMotionScale.coerceAtLeast(0.01f)).toDouble()
                if (startNanos < 0L) startNanos = nanos
                val elapsed = (nanos - startNanos) / 1_000_000_000.0 / s
                if (!cardDone) {
                    curCard = cardSim.positionAt(elapsed).toFloat().coerceIn(0f, 1f)
                    layer.zoomFlightValue = curCard
                    layer.zoomFlightVelocity = cardSim.velocityAt(elapsed).toFloat()
                    layer.fallbackAlpha = initialAlpha * fallbackFade(elapsed, t.durationMillis)
                    layer.updateAnimationTiming((elapsed * 1000.0).toFloat(), s.toFloat())
                    if (cardSim.isSettled(elapsed) && (layer.capturedAnchor != null || layer.fallbackAlpha <= 0f)) {
                        cardDone = true
                        layer.zoomCardLanded = true
                        layer.zoomFlightValue = 0f
                        layer.zoomFlightVelocity = 0f
                        layer.finishAnimationTiming()
                        layer.hiddenSourceId?.let { sourceRegistry.unmarkHidden(it) }
                        layer.hiddenSourceId = null
                    }
                }
                curCov = covSim.positionAt(elapsed).toFloat().coerceIn(0f, 1f)
                covDone = covSim.isSettled(elapsed)
            }
            if (!cardDone) layer.progress.snapTo(curCard) else layer.progress.snapTo(0f)
            layer.coveredRecede.snapTo(curCov)
            if (cardDone && covDone) break
        }
        layer.zoomFlightValue = 0f
        layer.zoomFlightVelocity = 0f
        layer.progress.snapTo(0f)
        layer.coveredRecede.snapTo(0f)
        layer.finishAnimationTiming()
        return
    }

    // 3-track source-card morph close (`CardLift` / `ContainerTransform`)
    if (layer.capturedAnchor != null &&
        (t.effect == OpalusPageTransition.Effect.CardLift || t.effect == OpalusPageTransition.Effect.ContainerTransform)
    ) {
        val isMaterial = t.effect == OpalusPageTransition.Effect.ContainerTransform
        val closeSpec = if (isMaterial) MaterialContainerMorphSpring else OpalusMotionSprings.Page
        val maxBaseDurationMs = max(
            closeSpec.estimatedDurationMillis(layer.progress.value, 0f),
            max(
                closeSpec.estimatedDurationMillis(layer.morphMove.value, 0f),
                closeSpec.estimatedDurationMillis(layer.morphClip.value, 0f),
            ),
        )
        layer.beginAnimationTiming(layer.progress.value, maxBaseDurationMs, effectiveScale)
        coroutineScope {
            if (layer.morphBack.value != 0f) {
                launch { layer.morphBack.animateNavWallClock(0f, closeSpec, durationMultiplier = scale) }
            }
            launch { layer.morphMove.animateNavWallClock(0f, closeSpec, durationMultiplier = scale) }
            launch { layer.morphClip.animateNavWallClock(0f, closeSpec, durationMultiplier = scale) }
            layer.progress.animateNavWallClock(
                targetValue = 0f,
                animationSpec = closeSpec,
                durationMultiplier = scale,
                onTimingFrame = { logicalElapsedMs, effScale ->
                    layer.updateAnimationTiming(logicalElapsedMs, effScale)
                },
            )
        }
        layer.finishAnimationTiming()
        return
    }

    val startProg = layer.progress.value
    if (t.effect == OpalusPageTransition.Effect.IosPush) {
        layer.progress.animateNavWallClock(
            targetValue = 0f,
            animationSpec = tween(t.durationMillis, easing = OpalusMotionCurves.IosPush),
            durationMultiplier = scale,
            onTimingStart = { baseMs, effScale -> layer.beginAnimationTiming(startProg, baseMs, effScale) },
            onTimingFrame = { logicalElapsedMs, effScale -> layer.updateAnimationTiming(logicalElapsedMs, effScale) },
        )
    } else {
        layer.progress.animateNavWallClock(
            targetValue = 0f,
            animationSpec = exitSpringFor(t),
            durationMultiplier = scale,
            onTimingStart = { baseMs, effScale -> layer.beginAnimationTiming(startProg, baseMs, effScale) },
            onTimingFrame = { logicalElapsedMs, effScale -> layer.updateAnimationTiming(logicalElapsedMs, effScale) },
        )
    }
    layer.finishAnimationTiming()
}
