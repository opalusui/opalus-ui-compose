package io.github.opalusui.playground

import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.*
import io.github.opalusui.opalus.ui.liquid.controls.LiquidIconButton
import io.github.opalusui.opalus.ui.navigation.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private enum class SurfaceSlot { Page, Flight, Overview }
private val card = HandoffPose(scale = .58f)

@Composable
internal fun HandoffLab(
    l: Language,
    motionScale: Float,
    onMotionScaleChange: (Float) -> Unit,
    onBack: () -> Unit,
) {
    var inertia by remember { mutableStateOf(true) }
    var pose by remember { mutableStateOf(HandoffPose()) }
    var flight by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()
    val layer = rememberOpalusMovableLayer(SurfaceSlot.Page) {
        // Intentionally local: recreating this page would lose the tally.
        var count by remember { mutableIntStateOf(0) }
        Column(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xff225555), Color(0xff102637)))),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(l("随手计数", "Tally", "カウンター", "카운터"), color = Color(0xffabebd7), fontSize = 18.sp)
            Text("$count", color = Color.White, fontSize = 62.sp)
            Button({ count++ }, colors = ButtonDefaults.buttonColors(Color(0xffadf6d9), Color(0xff123736))) { Text("+ 1") }
        }
    }
    fun settle(minimize: Boolean, velocity: Velocity = Velocity.Zero) {
        flight?.cancel()
        layer.moveTo(SurfaceSlot.Flight)
        val end = if (minimize) card else HandoffPose()
        val start = pose
        val scale = motionScale.coerceAtLeast(0f)
        flight = scope.launch {
            val speed = if (inertia && scale > 0f) Velocity(velocity.x / scale, velocity.y / scale) else Velocity.Zero
            animateHandoff(start, end, speed, (380 * scale).toInt()) { pose = it }
            layer.moveTo(if (minimize) SurfaceSlot.Overview else SurfaceSlot.Page)
        }
    }
    val latestSettle by rememberUpdatedState(::settle)
    val colors = MaterialTheme.colorScheme
    val back = l("返回", "Back", "戻る", "뒤로")
    Column(Modifier.fillMaxSize().background(colors.surface).safeDrawingPadding().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.widthIn(max = 620.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            LiquidIconButton(onBack, Modifier.excludeSwipeBack().semantics { contentDescription = back }) { Chevron(reverse = true) }
            Spacer(Modifier.width(12.dp))
            Text(
                l("多任务与惯性", "Multitasking & momentum", "マルチタスクと慣性", "멀티태스킹과 관성"),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f),
            )
            SwipeDirectionHintPill(
                l = l,
                transition = io.github.opalusui.opalus.ui.animation.OpalusPageTransitions.Ios.Push.withPlaygroundInterruption(),
                customLabel = l("↑ 上滑收起 · → 右滑返回", "↑ Minimize · → Back", "↑ 縮小 · → 右戻り", "↑ 축소 · → 뒤로"),
            )
        }
        Box(Modifier.widthIn(max = 620.dp).fillMaxWidth().weight(1f).clip(RoundedCornerShape(26.dp))
            .background(colors.surfaceVariant).excludeSwipeBack().pointerInput(layer) {
                awaitEachGesture {
                    val down = awaitFirstDown(false)
                    if (down.type == PointerType.Mouse && !currentEvent.buttons.isPrimaryPressed) return@awaitEachGesture
                    val origin = size
                    val tracker = VelocityTracker()
                    tracker.addPosition(down.uptimeMillis, down.position)
                    var start: HandoffPose? = null
                    var released = false
                    try {
                        while (true) {
                            val c = awaitPointerEvent(PointerEventPass.Initial).changes.singleOrNull() ?: break
                            if (c.id != down.id || c.isConsumed || size != origin) break
                            tracker.addPosition(c.uptimeMillis, c.position)
                            val delta = c.position - down.position
                            if (start == null) {
                                if (!c.pressed) break
                                if (delta.getDistance() < viewConfiguration.touchSlop) continue
                                flight?.cancel()
                                start = pose
                                layer.moveTo(SurfaceSlot.Flight)
                            }
                            c.consume()
                            val zoom = (start.scale + delta.y / origin.height.coerceAtLeast(1)).coerceIn(.45f, 1f)
                            pose = HandoffPose(start.offset + delta, zoom)
                            if (!c.pressed) {
                                val v = tracker.calculateVelocity()
                                released = true
                                latestSettle(zoom + v.y * .10f / origin.height.coerceAtLeast(1) < .82f, v)
                                break
                            }
                        }
                    } finally {
                        if (!released && start != null) latestSettle(start.scale < .82f, Velocity.Zero)
                    }
                }
            }, contentAlignment = Alignment.Center) {
            for (side in listOf(-1, 1)) {
                Box(Modifier.fillMaxSize().graphicsLayer {
                    scaleX = .52f; scaleY = .52f; translationX = side * size.width * .61f
                }.clip(RoundedCornerShape(28.dp)).background(if (side < 0) Color(0xff9082c9) else Color(0xffdd9265)))
            }
            for (slot in SurfaceSlot.entries) {
                key(slot) {
                    Box(Modifier.fillMaxSize().graphicsLayer {
                        translationX = pose.offset.x; translationY = pose.offset.y
                        scaleX = pose.scale; scaleY = pose.scale
                    }.clip(RoundedCornerShape(26.dp))) {
                        layer.Slot(slot)
                        if (slot == SurfaceSlot.Overview && layer.host == slot) {
                            Box(Modifier.fillMaxSize().clickable { settle(false) })
                        }
                    }
                }
            }
            if (layer.host == SurfaceSlot.Overview) Text(l("轻点卡片展开", "Tap to reopen", "タップして展開", "눌러서 펼치기"), Modifier.align(Alignment.BottomCenter).padding(12.dp))
        }
        MotionScaleSliderCard(
            l = l,
            motionScale = motionScale,
            onMotionScaleChange = onMotionScaleChange,
            modifier = Modifier.widthIn(max = 620.dp),
        )
        Row(Modifier.widthIn(max = 620.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Text(l("继承松手速度", "Carry release velocity", "慣性を引き継ぐ", "놓을 때의 속도 유지"), style = MaterialTheme.typography.titleMedium)
                Text(l("先点 +1，再斜向上甩。展开后计数会保留。", "Tap +1, then flick diagonally up. Reopen to check the count.", "+1 を押し、斜め上に払っても数字は残ります。", "+1을 누르고 대각선 위로 밀어도 숫자가 유지돼요."), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
            Switch(inertia, { inertia = it }, Modifier.excludeSwipeBack())
        }
    }
}
