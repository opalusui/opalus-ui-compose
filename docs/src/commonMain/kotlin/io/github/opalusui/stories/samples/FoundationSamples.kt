package io.github.opalusui.stories

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSegmentedControl
import io.github.opalusui.opalus.ui.liquid.foundation.ConcentricRoundedShape
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassSurface
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidScrollEdgeStyle
import io.github.opalusui.opalus.ui.liquid.foundation.liquidScrollEdgeEffect

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LiquidGlassSurfaceSample(shell: SampleShell) {

    shell(null) { env ->
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            LiquidGlassSurface(
                modifier = Modifier.size(148.dp, 80.dp),
                shape = RoundedCornerShape(24.dp),
                style = LiquidGlassDefaults.regular(isDark = env.isDark)
            ) { Text("Regular", fontWeight = FontWeight.SemiBold) }

            LiquidGlassSurface(
                modifier = Modifier.size(148.dp, 80.dp),
                shape = RoundedCornerShape(24.dp),
                style = LiquidGlassDefaults.clear(isDark = env.isDark)
            ) { Text("Clear", fontWeight = FontWeight.SemiBold) }

            LiquidGlassSurface(
                modifier = Modifier.size(148.dp, 80.dp),
                shape = RoundedCornerShape(24.dp),
                style = LiquidGlassDefaults.clear(isDark = env.isDark, dimmingScrim = true),
                contentColor = Color.White
            ) { Text("Clear + Dim", fontWeight = FontWeight.SemiBold) }

            LiquidGlassSurface(
                modifier = Modifier.size(148.dp, 80.dp),
                shape = RoundedCornerShape(24.dp),
                style = LiquidGlassDefaults.prominent(isDark = env.isDark, accentColor = env.accent),
                contentColor = Color.White
            ) { Text("Prominent", fontWeight = FontWeight.SemiBold) }

            LiquidGlassSurface(
                modifier = Modifier.size(148.dp, 80.dp),
                shape = RoundedCornerShape(24.dp),
                style = LiquidGlassDefaults.frosted(isDark = env.isDark)
            ) { Text("Frosted", fontWeight = FontWeight.SemiBold) }

            LiquidGlassSurface(
                modifier = Modifier.size(148.dp, 80.dp),
                shape = RoundedCornerShape(24.dp),
                style = LiquidGlassDefaults.solid(isDark = env.isDark)
            ) { Text("Solid (100%)", fontWeight = FontWeight.SemiBold) }

            LiquidGlassSurface(
                modifier = Modifier.size(148.dp, 80.dp),
                shape = RoundedCornerShape(24.dp),
                style = LiquidGlassDefaults.identity()
            ) { Text("Identity", fontWeight = FontWeight.SemiBold, color = if (env.isDark) Color.White else Color.Black) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LiquidLayoutEffectsSample(shell: SampleShell) {
    var edgeStyleIndex by remember { mutableIntStateOf(0) }
    shell(null) { env ->
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            LiquidGlassSurface(
                modifier = Modifier.size(210.dp, 88.dp),
                shape = ConcentricRoundedShape(outerCornerRadius = 28.dp, inset = 0.dp),
                style = LiquidGlassDefaults.regular(isDark = env.isDark)
            ) {
                Box(Modifier.fillMaxSize().padding(8.dp)) {
                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxSize(),
                        shape = ConcentricRoundedShape(outerCornerRadius = 28.dp, inset = 8.dp),
                        style = LiquidGlassDefaults.clear(isDark = env.isDark)
                    ) {
                        Text("Outer 28dp → Inner 20dp", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Edge Style:", fontWeight = FontWeight.SemiBold, color = if (env.isDark) Color.White else Color(0xFF111827))
            LiquidSegmentedControl(
                items = listOf("Soft", "Hard", "Hidden"),
                selectedIndex = edgeStyleIndex,
                onSelectedIndexChange = { edgeStyleIndex = it },
                modifier = Modifier.width(220.dp)
            )
        }

        val edgeStyle = when (edgeStyleIndex) {
            1 -> LiquidScrollEdgeStyle.Hard
            2 -> LiquidScrollEdgeStyle.Hidden
            else -> LiquidScrollEdgeStyle.Soft
        }
        Box(modifier = Modifier.fillMaxWidth().height(136.dp).clip(RoundedCornerShape(18.dp))) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .liquidScrollEdgeEffect(style = edgeStyle, extent = 48.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                repeat(8) { i ->
                    Text(
                        "Scrollable Row #${i + 1} — descenders (g/y/p) dissolve cleanly without clipping",
                        fontSize = 13.sp,
                        color = if (env.isDark) Color.White.copy(alpha = 0.90f) else Color(0xFF1F2937)
                    )
                }
            }
            LiquidGlassSurface(
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 6.dp).height(26.dp),
                style = LiquidGlassDefaults.clear(isDark = env.isDark, dimmingScrim = true),
                contentColor = Color.White
            ) {
                Text("Floating Bar · ${edgeStyle.name}", fontSize = 11.sp, modifier = Modifier.padding(horizontal = 12.dp))
            }
        }
    }
}
