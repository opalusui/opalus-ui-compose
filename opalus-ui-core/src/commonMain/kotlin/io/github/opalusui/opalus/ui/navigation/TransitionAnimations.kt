package io.github.opalusui.opalus.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.runtime.withFrameNanos
import io.github.opalusui.opalus.ui.animation.OpalusMotionCurves
import io.github.opalusui.opalus.ui.animation.OpalusMotionSprings
import io.github.opalusui.opalus.ui.animation.OpalusPageTransition
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

internal suspend fun <T : Any> runEnterAnimation(
    layer: LayerRecord<T>,
    sourceRegistry: OpalusTransitionSourceRegistry,
    durationScaleProvider: () -> Float,
) {
    val t = layer.transition
    val scale = durationScaleProvider().coerceAtLeast(0f)
    if (scale <= 0f || t.durationMillis == 0 || t.effect == OpalusPageTransition.Effect.None) {
        layer.zoomFlightValue = 1f
        layer.zoomFlightVelocity = 0f
        layer.progress.snapTo(1f)
        layer.morphMove.snapTo(1f)
        layer.morphClip.snapTo(1f)
        layer.morphBack.snapTo(0f)
        layer.coveredRecede.snapTo(1f)
        if (!t.shouldHideSource) {
            layer.hiddenSourceId?.let { sourceRegistry.unmarkHidden(it) }
            layer.hiddenSourceId = null
        }
        return
    }
    // Let a brand-new layer finish its initial composition & layout frame before starting the
    // animation clock so heavy first-frame composition never skips the opening 50–90% of motion.
    if (layer.progress.value <= 0.001f && layer.zoomFlightValue <= 0.001f) {
        withFrameNanos { }
    }
    if (t.effect == OpalusPageTransition.Effect.IosZoom) {
        val start = layer.zoomFlightValue.toDouble().coerceIn(0.0, 1.0)
        val grab = layer.zoomGrab
        val sim = OpalusSpringSimulation(
            params = OpalusSpringPresets.ZoomPush,
            start = start,
            end = 1.0,
            velocity = layer.zoomFlightVelocity.toDouble(),
        )
        layer.isZoomPushing = true
        var lastNanos = -1L
        var elapsedSec = 0.0
        var frameIdx = 0
        try {
            while (true) {
                var done = false
                var curVal = 1f
                withFrameNanos { nanos ->
                    val s = durationScaleProvider().coerceAtLeast(0.01f).toDouble()
                    if (lastNanos >= 0L) {
                        val maxStep = if (frameIdx <= 2) 0.025 else 0.100
                        val dt = ((nanos - lastNanos) / 1_000_000_000.0).coerceIn(0.0, maxStep)
                        elapsedSec += dt / s
                    }
                    lastNanos = nanos
                    frameIdx++
                    val x = sim.x(elapsedSec)
                    val dx = sim.dx(elapsedSec)
                    curVal = x.toFloat().coerceIn(0f, 1f)
                    layer.zoomFlightValue = curVal
                    layer.zoomFlightVelocity = dx.toFloat()
                    done = sim.isDone(elapsedSec)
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
        coroutineScope {
            if (layer.morphBack.value != 0f) {
                launch { layer.morphBack.animateNavWallClock(0f, SourceMorphCancelSpring, durationMultiplier = scale) }
            }
            launch { layer.morphMove.animateNavWallClock(1f, moveSpec, durationMultiplier = scale) }
            launch { layer.morphClip.animateNavWallClock(1f, clipSpec, durationMultiplier = scale) }
            layer.progress.animateNavWallClock(1f, scaleSpec, durationMultiplier = scale)
        }
        if (!layer.isExiting && !t.shouldHideSource) {
            layer.hiddenSourceId?.let { sourceRegistry.unmarkHidden(it) }
            layer.hiddenSourceId = null
        }
        return
    }

    if (t.effect == OpalusPageTransition.Effect.IosPush) {
        layer.progress.animateNavWallClock(
            targetValue = 1f,
            animationSpec = tween(t.durationMillis, easing = OpalusMotionCurves.IosPush),
            durationMultiplier = scale,
        )
    } else {
        layer.progress.animateNavWallClock(
            targetValue = 1f,
            animationSpec = enterSpringFor(t),
            durationMultiplier = scale,
        )
    }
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
    if (scale <= 0f || t.durationMillis == 0 || t.effect == OpalusPageTransition.Effect.None) {
        layer.zoomFlightValue = 0f
        layer.zoomFlightVelocity = 0f
        layer.progress.snapTo(0f)
        layer.morphMove.snapTo(0f)
        layer.morphClip.snapTo(0f)
        layer.morphBack.snapTo(0f)
        layer.coveredRecede.snapTo(0f)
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
        val cardSim = OpalusSpringSimulation(spring, start, 0.0, 0.0)
        val covSim = OpalusSpringSimulation(OpalusSpringPresets.ZoomCoveredReturn, startRecede, 0.0, 0.0)
        var startNanos = -1L
        var cardDone = false
        while (true) {
            var covDone = false
            var curCard = 0f
            var curCov = 0f
            withFrameNanos { nanos ->
                val s = durationScaleProvider().coerceAtLeast(0.01f).toDouble()
                if (startNanos < 0L) startNanos = nanos
                val elapsed = (nanos - startNanos) / 1_000_000_000.0 / s
                if (!cardDone) {
                    curCard = cardSim.x(elapsed).toFloat().coerceIn(0f, 1f)
                    layer.zoomFlightValue = curCard
                    layer.zoomFlightVelocity = cardSim.dx(elapsed).toFloat()
                    layer.fallbackAlpha = initialAlpha * fallbackFade(elapsed, t.durationMillis)
                    if (cardSim.isDone(elapsed) && (layer.capturedAnchor != null || layer.fallbackAlpha <= 0f)) {
                        cardDone = true
                        layer.zoomCardLanded = true
                        layer.zoomFlightValue = 0f
                        layer.zoomFlightVelocity = 0f
                        layer.hiddenSourceId?.let { sourceRegistry.unmarkHidden(it) }
                        layer.hiddenSourceId = null
                    }
                }
                curCov = covSim.x(elapsed).toFloat().coerceIn(0f, 1f)
                covDone = covSim.isDone(elapsed)
            }
            if (!cardDone) layer.progress.snapTo(curCard) else layer.progress.snapTo(0f)
            layer.coveredRecede.snapTo(curCov)
            if (cardDone && covDone) break
        }
        layer.zoomFlightValue = 0f
        layer.zoomFlightVelocity = 0f
        layer.progress.snapTo(0f)
        layer.coveredRecede.snapTo(0f)
        return
    }

    // 3-track source-card morph close (`CardLift` / `ContainerTransform`)
    if (layer.capturedAnchor != null &&
        (t.effect == OpalusPageTransition.Effect.CardLift || t.effect == OpalusPageTransition.Effect.ContainerTransform)
    ) {
        val isMaterial = t.effect == OpalusPageTransition.Effect.ContainerTransform
        val closeSpec = if (isMaterial) MaterialContainerMorphSpring else OpalusMotionSprings.Page
        coroutineScope {
            if (layer.morphBack.value != 0f) {
                launch { layer.morphBack.animateNavWallClock(0f, closeSpec, durationMultiplier = scale) }
            }
            launch { layer.morphMove.animateNavWallClock(0f, closeSpec, durationMultiplier = scale) }
            launch { layer.morphClip.animateNavWallClock(0f, closeSpec, durationMultiplier = scale) }
            layer.progress.animateNavWallClock(0f, closeSpec, durationMultiplier = scale)
        }
        return
    }

    if (t.effect == OpalusPageTransition.Effect.IosPush) {
        layer.progress.animateNavWallClock(
            targetValue = 0f,
            animationSpec = tween(t.durationMillis, easing = OpalusMotionCurves.IosPush),
            durationMultiplier = scale,
        )
    } else {
        layer.progress.animateNavWallClock(
            targetValue = 0f,
            animationSpec = exitSpringFor(t),
            durationMultiplier = scale,
        )
    }
}
