package io.github.opalusui.opalus.ui.liquid

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.abs
import kotlin.math.roundToInt

class DampedDragAnimation(
    private val animationScope: CoroutineScope,
    val initialValue: Float,
    initialValueRange: ClosedRange<Float>,
    val visibilityThreshold: Float,
    val initialScale: Float,
    val pressedScale: Float = 1.03f,
    val pressedScaleX: Float = pressedScale,
    val pressedScaleY: Float = pressedScale,
    val tabsCount: Int = 1,
    initialPhysics: LiquidTabBarPhysics = LiquidTabBarDefaults.physics(),
    val onDragStarted: DampedDragAnimation.(position: Offset) -> Unit = {},
    val onDragStopped: DampedDragAnimation.() -> Unit = {},
    val onDrag: DampedDragAnimation.(size: IntSize, dragAmount: Offset) -> Unit = { _, _ -> },
    val onAnimationSettled: (Int) -> Unit = {}
) {
    var valueRange: ClosedRange<Float> by mutableStateOf(initialValueRange)
    var physics: LiquidTabBarPhysics by mutableStateOf(initialPhysics)

    // Reuse immutable specs, but keep independent animation values and velocities for interruptions.
    private class Specs(val config: LiquidTabBarPhysics, threshold: Float) {
        val velocity = spring(config.dragDampingRatio, config.dragStiffness * 1.5f, threshold * 10f)
        val grow = spring(config.growDampingRatio, config.growStiffness, 0.001f)
        private val elasticity = config.dropletElasticity.coerceIn(0f, 1f)
        val shrink = spring(
            (config.shrinkDampingRatio * (1.15f - 0.50f * elasticity)).coerceIn(0.35f, 1f),
            (config.shrinkStiffness * (1.50f - 0.70f * elasticity)).coerceIn(100f, 850f),
            0.001f
        )
        val scaleGrow: AnimationSpec<Float> = config.platterActivationDurationMillis?.let {
            tween(it.coerceAtLeast(1), easing = FastOutSlowInEasing)
        } ?: spring(config.growDampingRatio, config.growStiffness * 0.9f, 0.001f)
        val scaleShrink = spring(config.shrinkDampingRatio, config.shrinkStiffness, 0.001f)
        val peak = spring<Float>(1f, config.dockingStiffness.coerceAtLeast(360f))
        val dock = spring<Float>(config.dockingDampingRatio, config.dockingStiffness)
        val shapeShrink = tween<Float>(240, easing = FastOutSlowInEasing)
    }

    private var cachedSpecs = Specs(initialPhysics, visibilityThreshold)
    private val specs: Specs
        get() {
            val current = physics
            if (cachedSpecs.config !== current) cachedSpecs = Specs(current, visibilityThreshold)
            return cachedSpecs
        }

    private val valueAnimation =
        Animatable(initialValue, visibilityThreshold)
    private val velocityAnimation =
        Animatable(0f, 5f)
    private val pressProgressAnimation =
        Animatable(0f, 0.001f)
    private val shapeProgressAnimation =
        Animatable(0f, 0.001f)
    private val scaleXAnimation =
        Animatable(initialScale, 0.001f)
    private val scaleYAnimation =
        Animatable(initialScale, 0.001f)

    // Drag simulation is already integrated manually. Keeping its two values in
    // primitive snapshot states avoids invoking Animatable's mutator machinery
    // twice for every pointer frame on WASM.
    private var dragValue by mutableFloatStateOf(initialValue)
    private var dragVelocity by mutableFloatStateOf(0f)
    private var dragFrameActive by mutableStateOf(false)

    val value: Float get() = if (dragFrameActive) dragValue else valueAnimation.value
    val progress: Float get() = (value - valueRange.start) / (valueRange.endInclusive - valueRange.start)
    val targetValue: Float get() = if (dragFrameActive) dragTargetValue else valueAnimation.targetValue
    val pressProgress: Float get() = pressProgressAnimation.value
    val shapeProgress: Float get() = shapeProgressAnimation.value.coerceIn(0f, 1f)
    val scaleX: Float get() = scaleXAnimation.value
    val scaleY: Float get() = scaleYAnimation.value
    val velocity: Float get() = if (dragFrameActive) dragVelocity else velocityAnimation.value
    val jelly: Float get() = 0f

    val modifier: Modifier = Modifier.pointerInput(Unit) {
        inspectDragGestures(
            onDragStart = { down ->
                onDragStarted(down.position)
                press()
            },
            onDragEnd = {
                onDragStopped()
                release()
            },
            onDragCancel = {
                onDragStopped()
                release()
            }
        ) { change, dragAmount ->
            onDrag(size, dragAmount)
        }
    }

    private var pressJob: Job? = null
    private var snapJob: Job? = null
    private var prewarmJob: Job? = null
    private var animationToken: Long = 0L

    suspend fun prewarm() {
        if (isDragging) return
        coroutineScope {
            val job = launch {
                withFrameNanos { }
                // Warm each distinct evaluator once before the first gesture.
                with(specs) {
                    grow.vectorize(Float.VectorConverter)
                    shrink.vectorize(Float.VectorConverter)
                    scaleGrow.vectorize(Float.VectorConverter)
                    scaleShrink.vectorize(Float.VectorConverter)
                    dock.vectorize(Float.VectorConverter)
                    velocity.vectorize(Float.VectorConverter)
                }

                // Exercise non-identity layer transforms for one frame.
                pressProgressAnimation.snapTo(0.001f)
                shapeProgressAnimation.snapTo(0.001f)
                scaleXAnimation.snapTo(initialScale + 0.0001f)
                scaleYAnimation.snapTo(initialScale + 0.0001f)
                withFrameNanos { }

                pressProgressAnimation.snapTo(0f)
                shapeProgressAnimation.snapTo(0f)
                scaleXAnimation.snapTo(initialScale)
                scaleYAnimation.snapTo(initialScale)
                withFrameNanos { }
            }
            prewarmJob = job
            job.join()
        }
    }

    fun press() {
        prewarmJob?.cancel()
        snapJob?.cancel()
        pressJob?.cancel()
        dragJob?.cancel()
        isDragging = true
        currentSimVelocity = 0f
        dragValue = valueAnimation.value
        dragVelocity = 0f
        dragFrameActive = true
        animationToken++
        pressJob = animationScope.launch {
            launch {
                pressProgressAnimation.animateTo(1f, specs.grow)
            }
            launch {
                shapeProgressAnimation.animateTo(1f, specs.grow)
            }
            launch {
                scaleXAnimation.animateTo(physics.platterActiveScaleX, specs.scaleGrow)
            }
            launch {
                scaleYAnimation.animateTo(physics.platterActiveScaleY, specs.scaleGrow)
            }
        }
    }

    fun release() {
        isDragging = false
        animateToValue(dragTargetValue)
    }

    private var dragJob: Job? = null
    private var dragTargetValue: Float = initialValue
    private var isDragging: Boolean = false
    private var currentSimVelocity: Float = 0f

    private fun startDragSimulationIfNeeded() {
        if (dragJob != null && dragJob!!.isActive) return
        dragJob = animationScope.launch {
            var lastFrameTimeNanos = 0L
            var currentPos = dragValue

            simulation@ while (isActive && isDragging) {
                val nowNanos = withFrameNanos { it }
                if (lastFrameTimeNanos == 0L) {
                    lastFrameTimeNanos = nowNanos
                    continue
                }
                val dt = ((nowNanos - lastFrameTimeNanos) / 1_000_000_000.0).toFloat().coerceIn(0.001f, 0.05f)
                lastFrameTimeNanos = nowNanos

                // 4 次子迭代保证连续物理积分的稳定性
                val subSteps = 4
                val subDt = dt / subSteps
                val target = dragTargetValue
                val currentPhysics = physics
                val minBound = valueRange.start
                val maxBound = valueRange.endInclusive
                val maxTab = (tabsCount - 1).toFloat().coerceAtLeast(0f)
                val fixedBounceSpeed = currentPhysics.overhangBounceAmplitude *
                    currentPhysics.dropletElasticity.coerceIn(0.4f, 1.6f)

                for (i in 0 until subSteps) {
                    // 当处于边界伸缩区时，平滑过渡到回正刚度与阻尼，回正速度更柔和舒缓
                    val overhangDepth = when {
                        currentPos < 0f -> -currentPos
                        currentPos > maxTab -> currentPos - maxTab
                        else -> 0f
                    }
                    val blend = (overhangDepth * 2.5f).coerceIn(0f, 1f)
                    val k = (1f - blend) * currentPhysics.dragStiffness + blend * currentPhysics.overhangSettlingStiffness
                    val zeta = (1f - blend) * currentPhysics.dragDampingRatio + blend * currentPhysics.overhangSettlingDampingRatio
                    val c = 2f * zeta * kotlin.math.sqrt(k)

                    val fSpring = k * (target - currentPos)
                    val fDamping = -c * currentSimVelocity
                    val a = fSpring + fDamping
                    currentSimVelocity += a * subDt
                    currentPos += currentSimVelocity * subDt

                    // 严密物理边界碰撞约束：定值反弹冲量与固定缓冲限位（拉过之后轻微弹一下，回正更慢，且弹性幅度严格与手速解耦）
                    if (currentPos < minBound) {
                        currentPos = minBound
                        if (currentSimVelocity < -0.05f) {
                            // 撞击左侧最大物理缓冲限位：以定值冲量轻微反弹，杜绝随手势速度无限放大
                            currentSimVelocity = fixedBounceSpeed
                        } else {
                            currentSimVelocity = 0f
                        }
                    } else if (currentPos > maxBound) {
                        currentPos = maxBound
                        if (currentSimVelocity > 0.05f) {
                            // 撞击右侧最大物理缓冲限位：以定值冲量轻微反弹，杜绝随手势速度无限放大
                            currentSimVelocity = -fixedBounceSpeed
                        } else {
                            currentSimVelocity = 0f
                        }
                    }
                }

                currentPos = currentPos.coerceIn(minBound, maxBound)
                dragValue = currentPos
                dragVelocity = currentSimVelocity

                if (abs(currentPos - target) < 0.0005f && abs(currentSimVelocity) < 0.005f) {
                    currentPos = target
                    currentSimVelocity = 0f
                    valueAnimation.snapTo(target)
                    velocityAnimation.snapTo(0f)
                    dragValue = target
                    dragVelocity = 0f
                    dragFrameActive = false
                    // Stop scheduling frames while a stationary pointer keeps the
                    // same target. A later pointer move starts the simulation again.
                    isDragging = false
                    break@simulation
                }
            }
        }
    }

    fun updateValue(value: Float) {
        if (!dragFrameActive) {
            dragValue = valueAnimation.value
            dragVelocity = 0f
            dragFrameActive = true
        }
        dragTargetValue = value.coerceIn(valueRange)
        isDragging = true
        startDragSimulationIfNeeded()
    }

    fun animateToValue(value: Float) {
        val target = value.coerceIn(valueRange)
        isDragging = false
        dragJob?.cancel()
        pressJob?.cancel()
        snapJob?.cancel()
        val token = ++animationToken

        snapJob = animationScope.launch {
            try {
                if (dragFrameActive) {
                    // Transfer the current pointer position to the existing
                    // Animatable once, then keep the original docking springs.
                    valueAnimation.snapTo(dragValue)
                    velocityAnimation.snapTo(currentSimVelocity)
                    dragFrameActive = false
                }
                coroutineScope {
                    launch { scaleXAnimation.animateTo(initialScale, specs.scaleShrink) }
                    launch { scaleYAnimation.animateTo(initialScale, specs.scaleShrink) }
                    if (velocityAnimation.value != 0f || velocityAnimation.velocity != 0f) {
                        launch { velocityAnimation.animateTo(0f, specs.velocity) }
                    }

                    launch {
                        if (abs(valueAnimation.value - target) > physics.dockingShrinkThreshold) {
                            withTimeoutOrNull(600L) {
                                snapshotFlow { valueAnimation.value }
                                    .first { abs(it - target) < physics.dockingShrinkThreshold }
                            }
                        }
                        // Start both curves at the same docking threshold. Only size can overshoot.
                        launch { pressProgressAnimation.animateTo(0f, specs.shrink) }
                        shapeProgressAnimation.animateTo(0f, specs.shapeShrink)
                    }

                    launch {
                        val currentPos = valueAnimation.value
                        val dist = target - currentPos
                        val dir = when {
                            abs(dist) > 0.02f -> kotlin.math.sign(dist)
                            abs(currentSimVelocity) > 0.02f -> kotlin.math.sign(currentSimVelocity)
                            else -> 0f
                        }
                        // 定值过冲偏转：无论飞行距离是 0.2 个 Tab 还是 4 个 Tab，过冲幅度严格为定值，杜绝随距离无限放大
                        val fixedOvershoot = dir * (0.12f * physics.dockingInertiaFactor)

                        if (abs(dir) > 0f && abs(fixedOvershoot) > 0.005f) {
                            val peakTarget = (target + fixedOvershoot).coerceIn(valueRange)
                            valueAnimation.animateTo(peakTarget, specs.peak)
                        }
                        valueAnimation.animateTo(target, specs.dock)
                    }
                }
            } finally {
                // 核心保障：手指松开吸附 item 的时候必须 100% 还原到最开始 inactive 的状态
                if (token == animationToken) {
                    val settledTarget = target.coerceIn(valueRange)
                    valueAnimation.snapTo(settledTarget)
                    pressProgressAnimation.snapTo(0f)
                    shapeProgressAnimation.snapTo(0f)
                    scaleXAnimation.snapTo(initialScale)
                    scaleYAnimation.snapTo(initialScale)
                    velocityAnimation.snapTo(0f)
                    currentSimVelocity = 0f
                    onAnimationSettled(settledTarget.roundToInt())
                }
            }
        }
    }

}
