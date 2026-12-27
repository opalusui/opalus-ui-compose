package io.github.opalusui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import io.github.opalusui.i18n.l10n
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidRenderQuality
import kotlin.math.roundToInt

// Compose frame-clock estimates, not GPU timings. Sampling ends after five seconds or on collapse.
@Composable
internal fun LiquidFramePanel(quality: LiquidRenderQuality, switchedAt: String?) {
    var target by remember { mutableIntStateOf(60) }
    var run by remember { mutableIntStateOf(0) }
    var report by remember(quality, target, run) { mutableStateOf("—") }
    var sampling by remember(quality, target, run) { mutableStateOf(true) }
    val missedLabel = l10n("Est. dropped", "估算掉帧", "推定欠落", "예상 누락")
    LaunchedEffect(quality, target, run, missedLabel) {
        sampling = true
        val start = withFrameNanos { it }
        var prev = start
        var lastUpdate = start
        var frames = 0
        var missed = 0
        while (prev - start < 5_000_000_000L) {
            val now = withFrameNanos { it }
            if (now <= prev) continue
            frames++
            val intervals = ((now - prev) * target / 1e9).roundToInt()
            missed += (intervals - 1).coerceAtLeast(0)
            prev = now
            val elapsed = now - start
            if (now - lastUpdate >= 500_000_000L || elapsed >= 5_000_000_000L) {
                lastUpdate = now
                val fps = (frames * 1e9 / elapsed).roundToInt()
                val frameMs = (elapsed / 1e5 / frames).roundToInt() / 10.0
                val percent = (missed * 1000.0 / (frames + missed)).roundToInt() / 10.0
                report = "$fps FPS  ·  $frameMs ms  ·  $missedLabel $percent%"
            }
        }
        sampling = false
    }
    val colors = MaterialTheme.colorScheme
    val label = MaterialTheme.typography.labelMedium
    Column(
        modifier = Modifier.fillMaxWidth().background(colors.surface).padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(l10n("Target", "目标", "目標", "목표"), style = label)
            for (hz in listOf(60, 90, 120, 144)) {
                Text(
                    "$hz",
                    Modifier.clip(RoundedCornerShape(12.dp))
                        .background(if (target == hz) colors.secondaryContainer else colors.surface)
                        .clickable { target = hz }.padding(horizontal = 8.dp, vertical = 6.dp),
                    color = if (target == hz) colors.onSecondaryContainer else colors.onSurfaceVariant,
                    style = label
                )
            }
            Text("Hz", style = label)
            Text(
                if (sampling) l10n("Sampling 5s", "采样中 5s", "計測中 5s", "측정 중 5s")
                else l10n("Retry", "重新采样", "再計測", "다시 측정"),
                modifier = Modifier.clickable(enabled = !sampling) { run++ }.padding(6.dp),
                color = colors.primary, style = label
            )
        }
        Text(report, style = label)
        val time = switchedAt?.let { " · ${l10n("Switched", "切换于", "切替", "전환")} $it UTC" }.orEmpty()
        Text("${quality.name}$time", color = colors.onSurfaceVariant, style = label)
    }
}
