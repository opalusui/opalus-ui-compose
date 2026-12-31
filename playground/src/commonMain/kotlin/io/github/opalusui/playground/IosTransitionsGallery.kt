package io.github.opalusui.playground

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import io.github.opalusui.opalus.ui.navigation.opalusTransitionClickable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.opalusui.opalus.ui.navigation.LocalOpalusZoomDestination
import io.github.opalusui.opalus.ui.navigation.excludeSwipeBack
import io.github.opalusui.opalus.ui.navigation.opalusMatchedTransitionSource
import io.github.opalusui.opalus.ui.navigation.opalusZoomAlignmentTarget
import io.github.opalusui.opalus.ui.liquid.controls.LiquidBadge
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButton
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButtonStyle
import io.github.opalusui.opalus.ui.liquid.controls.LiquidGroupBox
import io.github.opalusui.opalus.ui.liquid.controls.LiquidIconButton
import io.github.opalusui.opalus.ui.liquid.controls.LiquidList
import io.github.opalusui.opalus.ui.liquid.controls.LiquidListRow
import io.github.opalusui.opalus.ui.liquid.controls.LiquidProgressView
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal enum class SceneTheme {
    AuroraRidge,
    DuneDusk,
    EmeraldCove,
    CrimsonPeak,
    NightSkyline,
    AlpineMirror,
}

internal data class ShowcasePoster(
    val id: String,
    val title: String,
    val subtitle: String,
    val location: String,
    val cameraTag: String,
    val articleTag: String,
    val articleHeadline: String,
    val albumArtist: String,
    val trackDuration: String,
    val tempLabel: String,
    val weatherDesc: String,
    val color: Color,
    val accent: Color,
    val theme: SceneTheme,
)

internal val showcasePosters = listOf(
    ShowcasePoster(
        id = "Aurora",
        title = "Aurora Ridge",
        subtitle = "极光山谷",
        location = "Reykjavik",
        cameraTag = "24mm · f/1.8",
        articleTag = "摄影专题",
        articleHeadline = "在冰岛高地捕捉极光与星轨",
        albumArtist = "Nordic Echoes",
        trackDuration = "04:18",
        tempLabel = "2°",
        weatherDesc = "晴朗 · 极光可见",
        color = Color(0xFF173B6C),
        accent = Color(0xFF47E5B2),
        theme = SceneTheme.AuroraRidge,
    ),
    ShowcasePoster(
        id = "Dunes",
        title = "Dune Dusk",
        subtitle = "沙海落日",
        location = "Atacama",
        cameraTag = "50mm · f/2.0",
        articleTag = "光影笔记",
        articleHeadline = "黄金时刻的沙丘线条与暖调光影",
        albumArtist = "Solstice Tape",
        trackDuration = "03:42",
        tempLabel = "29°",
        weatherDesc = "晴空 · 微风",
        color = Color(0xFFC86D3B),
        accent = Color(0xFFFFCF6E),
        theme = SceneTheme.DuneDusk,
    ),
    ShowcasePoster(
        id = "Kelp",
        title = "Emerald Cove",
        subtitle = "翡翠海湾",
        location = "Okinawa",
        cameraTag = "35mm · f/2.8",
        articleTag = "海岸探索",
        articleHeadline = "潮汐退去后的礁石与透明浅海",
        albumArtist = "Tidal Drift",
        trackDuration = "05:06",
        tempLabel = "24°",
        weatherDesc = "多云 · 海风",
        color = Color(0xFF16697A),
        accent = Color(0xFF6EF3D6),
        theme = SceneTheme.EmeraldCove,
    ),
    ShowcasePoster(
        id = "Magma",
        title = "Crimson Peak",
        subtitle = "赤岩晚霞",
        location = "Dolomites",
        cameraTag = "70mm · f/2.8",
        articleTag = "山岳志",
        articleHeadline = "暮色染红白云岩峰顶的十分钟",
        albumArtist = "Amber Horizon",
        trackDuration = "03:55",
        tempLabel = "11°",
        weatherDesc = "晚霞 · 能见度佳",
        color = Color(0xFF8C2F39),
        accent = Color(0xFFFF8C69),
        theme = SceneTheme.CrimsonPeak,
    ),
    ShowcasePoster(
        id = "Nimbus",
        title = "Night Skyline",
        subtitle = "霓虹天际",
        location = "Tokyo",
        cameraTag = "28mm · f/1.4",
        articleTag = "城市漫游",
        articleHeadline = "雨后港区倒影与深夜电车光轨",
        albumArtist = "Midnight Metro",
        trackDuration = "04:40",
        tempLabel = "16°",
        weatherDesc = "微雨 · 夜景清晰",
        color = Color(0xFF2B235A),
        accent = Color(0xFFA78BFA),
        theme = SceneTheme.NightSkyline,
    ),
    ShowcasePoster(
        id = "Quartz",
        title = "Alpine Mirror",
        subtitle = "雪峰静湖",
        location = "Zermatt",
        cameraTag = "40mm · f/4.0",
        articleTag = "自然静观",
        articleHeadline = "清晨零风速下的冰川湖泊对称倒影",
        albumArtist = "Glacier Bloom",
        trackDuration = "04:05",
        tempLabel = "6°",
        weatherDesc = "薄雾 · 静风",
        color = Color(0xFF3B4D7A),
        accent = Color(0xFF93C5FD),
        theme = SceneTheme.AlpineMirror,
    ),
)

/**
 * Rich procedural vector landscape illustration rendered on Compose Canvas so every
 * showcase card looks crisp at any zoom scale without external image assets.
 */
@Composable
internal fun SceneIllustrationCanvas(
    poster: ShowcasePoster,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 1f || h <= 1f) return@Canvas

        when (poster.theme) {
            SceneTheme.AuroraRidge -> {
                drawRect(
                    Brush.verticalGradient(
                        listOf(Color(0xFF071326), Color(0xFF102A4C), Color(0xFF163D5C))
                    )
                )
                // Aurora ribbon glow
                val aurora = Path().apply {
                    moveTo(0f, h * 0.42f)
                    cubicTo(w * 0.25f, h * 0.14f, w * 0.60f, h * 0.50f, w, h * 0.20f)
                    lineTo(w, h * 0.46f)
                    cubicTo(w * 0.62f, h * 0.66f, w * 0.28f, h * 0.34f, 0f, h * 0.56f)
                    close()
                }
                drawPath(
                    aurora,
                    Brush.horizontalGradient(
                        listOf(
                            Color(0x002EE59D),
                            Color(0x8847E5B2),
                            Color(0xAA38BDF8),
                            Color(0x55A78BFA),
                            Color(0x00A78BFA),
                        )
                    ),
                )
                // Stars
                val starCoords = listOf(0.14f to 0.15f, 0.32f to 0.11f, 0.55f to 0.18f, 0.78f to 0.12f, 0.88f to 0.24f, 0.22f to 0.26f)
                starCoords.forEachIndexed { idx, (sx, sy) ->
                    drawCircle(Color.White.copy(alpha = if (idx % 2 == 0) 0.85f else 0.55f), radius = (1.4f + idx % 2) * density, center = Offset(w * sx, h * sy))
                }
                // Back mountain range
                val backPeak = Path().apply {
                    moveTo(0f, h)
                    lineTo(0f, h * 0.68f)
                    lineTo(w * 0.26f, h * 0.48f)
                    lineTo(w * 0.54f, h * 0.64f)
                    lineTo(w * 0.82f, h * 0.44f)
                    lineTo(w, h * 0.60f)
                    lineTo(w, h)
                    close()
                }
                drawPath(backPeak, Color(0xFF0E223D))
                // Foreground pine ridge
                val frontPeak = Path().apply {
                    moveTo(0f, h)
                    lineTo(0f, h * 0.78f)
                    lineTo(w * 0.34f, h * 0.66f)
                    lineTo(w * 0.68f, h * 0.76f)
                    lineTo(w, h * 0.64f)
                    lineTo(w, h)
                    close()
                }
                drawPath(frontPeak, Color(0xFF071324))
            }

            SceneTheme.DuneDusk -> {
                drawRect(
                    Brush.verticalGradient(
                        listOf(Color(0xFF3E1F47), Color(0xFFB5483A), Color(0xFFF3A75A))
                    )
                )
                // Warm setting sun + halo
                drawCircle(
                    Brush.radialGradient(
                        listOf(Color(0xFFFFF3C4), Color(0x88FFBE5C), Color.Transparent),
                        center = Offset(w * 0.66f, h * 0.36f),
                        radius = w * 0.38f,
                    ),
                    radius = w * 0.38f,
                    center = Offset(w * 0.66f, h * 0.36f),
                )
                drawCircle(Color(0xFFFFE599), radius = w * 0.13f, center = Offset(w * 0.66f, h * 0.36f))
                // Layered desert dunes
                val dune1 = Path().apply {
                    moveTo(0f, h)
                    lineTo(0f, h * 0.62f)
                    cubicTo(w * 0.28f, h * 0.48f, w * 0.62f, h * 0.68f, w, h * 0.56f)
                    lineTo(w, h)
                    close()
                }
                drawPath(dune1, Color(0xFFB8552E))
                val dune2 = Path().apply {
                    moveTo(0f, h)
                    lineTo(0f, h * 0.76f)
                    cubicTo(w * 0.35f, h * 0.62f, w * 0.72f, h * 0.80f, w, h * 0.68f)
                    lineTo(w, h)
                    close()
                }
                drawPath(dune2, Color(0xFF6B2B1F))
            }

            SceneTheme.EmeraldCove -> {
                drawRect(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0E4D64), Color(0xFF1D8A99), Color(0xFF64DFDF))
                    )
                )
                // Sunlit cloud band
                drawOval(Color.White.copy(alpha = 0.22f), topLeft = Offset(w * 0.1f, h * 0.14f), size = Size(w * 0.52f, h * 0.12f))
                drawOval(Color.White.copy(alpha = 0.16f), topLeft = Offset(w * 0.48f, h * 0.20f), size = Size(w * 0.42f, h * 0.10f))
                // Ocean horizon & waves
                drawRect(
                    Brush.verticalGradient(listOf(Color(0xFF127475), Color(0xFF0B3C49))),
                    topLeft = Offset(0f, h * 0.54f),
                    size = Size(w, h * 0.46f),
                )
                for (row in 0..3) {
                    val y = h * (0.60f + row * 0.09f)
                    val wave = Path().apply {
                        moveTo(0f, y)
                        cubicTo(w * 0.25f, y - h * 0.025f, w * 0.55f, y + h * 0.025f, w, y - h * 0.01f)
                    }
                    drawPath(wave, Color(0x55A8F9FF), style = Stroke(width = (1.6f + row * 0.4f) * density))
                }
                // Coastal cliff
                val cliff = Path().apply {
                    moveTo(0f, h * 0.54f)
                    lineTo(w * 0.36f, h * 0.54f)
                    lineTo(w * 0.24f, h * 0.38f)
                    lineTo(0f, h * 0.44f)
                    close()
                }
                drawPath(cliff, Color(0xFF0A2E36))
            }

            SceneTheme.CrimsonPeak -> {
                drawRect(
                    Brush.verticalGradient(
                        listOf(Color(0xFF2B1228), Color(0xFF7A283B), Color(0xFFE07A5F))
                    )
                )
                // Glowing crescent moon
                drawCircle(Color(0xFFFFE8D6), radius = w * 0.09f, center = Offset(w * 0.28f, h * 0.26f))
                drawCircle(Color(0xFF4F1C31), radius = w * 0.08f, center = Offset(w * 0.32f, h * 0.23f))
                // Dramatic jagged summit
                val summit = Path().apply {
                    moveTo(0f, h)
                    lineTo(0f, h * 0.66f)
                    lineTo(w * 0.22f, h * 0.56f)
                    lineTo(w * 0.50f, h * 0.36f)
                    lineTo(w * 0.74f, h * 0.58f)
                    lineTo(w, h * 0.48f)
                    lineTo(w, h)
                    close()
                }
                drawPath(summit, Color(0xFF4A192C))
                // Highlight facet
                val facet = Path().apply {
                    moveTo(w * 0.50f, h * 0.36f)
                    lineTo(w * 0.74f, h * 0.58f)
                    lineTo(w * 0.56f, h * 0.66f)
                    close()
                }
                drawPath(facet, Color(0x44FF9E7D))
                val base = Path().apply {
                    moveTo(0f, h)
                    lineTo(0f, h * 0.78f)
                    lineTo(w * 0.45f, h * 0.70f)
                    lineTo(w, h * 0.82f)
                    lineTo(w, h)
                    close()
                }
                drawPath(base, Color(0xFF230D1B))
            }

            SceneTheme.NightSkyline -> {
                drawRect(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0F1029), Color(0xFF251E54), Color(0xFF432C7A))
                    )
                )
                // Neon horizon glow
                drawRect(
                    Brush.verticalGradient(listOf(Color.Transparent, Color(0x66EC4899), Color(0x4438BDF8))),
                    topLeft = Offset(0f, h * 0.44f),
                    size = Size(w, h * 0.30f),
                )
                // City tower silhouettes + lit windows
                val towers = listOf(
                    Triple(0.05f, 0.14f, 0.42f),
                    Triple(0.21f, 0.18f, 0.52f),
                    Triple(0.42f, 0.15f, 0.60f),
                    Triple(0.60f, 0.18f, 0.48f),
                    Triple(0.80f, 0.15f, 0.40f),
                )
                towers.forEachIndexed { idx, (tx, tw, th) ->
                    val topY = h * (0.82f - th * 0.55f)
                    val bw = w * tw
                    val bh = h * 0.82f - topY
                    drawRoundRect(
                        color = Color(0xFF13112E),
                        topLeft = Offset(w * tx, topY),
                        size = Size(bw, bh),
                        cornerRadius = CornerRadius(3f * density),
                    )
                    // Subtle window dots
                    val winColor = if (idx % 2 == 0) Color(0xAAFFE082) else Color(0xAA7DD3FC)
                    for (r in 0..3) {
                        for (c in 0..1) {
                            drawRect(
                                winColor,
                                topLeft = Offset(w * tx + bw * (0.24f + c * 0.36f), topY + bh * (0.14f + r * 0.18f)),
                                size = Size(bw * 0.16f, bh * 0.07f),
                            )
                        }
                    }
                }
                // Water reflection floor
                drawRect(Color(0xFF0A091C), topLeft = Offset(0f, h * 0.80f), size = Size(w, h * 0.20f))
                drawLine(Color(0x77F472B6), Offset(w * 0.12f, h * 0.87f), Offset(w * 0.88f, h * 0.87f), strokeWidth = 2f * density)
            }

            SceneTheme.AlpineMirror -> {
                drawRect(
                    Brush.verticalGradient(
                        listOf(Color(0xFF1E325C), Color(0xFF4B6FA5), Color(0xFFC5DCF5))
                    )
                )
                // Upper snow peak
                val peak = Path().apply {
                    moveTo(0f, h * 0.58f)
                    lineTo(w * 0.26f, h * 0.32f)
                    lineTo(w * 0.46f, h * 0.46f)
                    lineTo(w * 0.72f, h * 0.24f)
                    lineTo(w, h * 0.52f)
                    lineTo(w, h * 0.58f)
                    close()
                }
                drawPath(peak, Color(0xFF283F6B))
                // Snow cap
                val snow = Path().apply {
                    moveTo(w * 0.72f, h * 0.24f)
                    lineTo(w * 0.81f, h * 0.34f)
                    lineTo(w * 0.65f, h * 0.34f)
                    close()
                }
                drawPath(snow, Color(0xEEFFFFFF))
                // Mirror lake + inverted reflection
                drawRect(
                    Brush.verticalGradient(listOf(Color(0xFF39588A), Color(0xFF182848))),
                    topLeft = Offset(0f, h * 0.58f),
                    size = Size(w, h * 0.42f),
                )
                val reflection = Path().apply {
                    moveTo(w * 0.50f, h * 0.58f)
                    lineTo(w * 0.72f, h * 0.86f)
                    lineTo(w * 0.94f, h * 0.58f)
                    close()
                }
                drawPath(reflection, Color(0x44A5C9FF))
            }
        }
    }
}

@Composable
internal fun PosterArtwork(
    poster: ShowcasePoster,
    modifier: Modifier = Modifier,
    showCameraBadge: Boolean = true,
) {
    Box(modifier = modifier) {
        SceneIllustrationCanvas(poster, Modifier.fillMaxSize())
        // Bottom readability scrim
        Box(
            Modifier
                .fillMaxWidth()
                .height(64.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.62f)))
                )
        )
        if (showCameraBadge) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.35f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(poster.cameraTag, color = Color.White.copy(alpha = 0.9f), fontSize = 9.sp, fontWeight = FontWeight.Medium)
            }
        }
        Column(
            Modifier.align(Alignment.BottomStart).padding(10.dp),
        ) {
            Text(poster.subtitle, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1)
            Text(poster.location, color = Color.White.copy(alpha = 0.78f), fontSize = 11.sp, maxLines = 1)
        }
    }
}

@Composable
private fun EditorialTriggerCard(
    poster: ShowcasePoster,
    sourceId: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    LiquidGroupBox(
        modifier = modifier,
        cornerRadius = 18.dp,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                LiquidBadge(text = poster.articleTag, tint = poster.color)
                Text(poster.location, color = colors.onSurfaceVariant, fontSize = 10.sp, maxLines = 1)
            }
            Text(
                poster.articleHeadline,
                color = colors.onSurface,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 16.sp,
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(82.dp)
                    .opalusMatchedTransitionSource(
                        id = sourceId,
                        cornerRadius = 10.dp,
                        containerColor = poster.color,
                        flightContent = { SceneIllustrationCanvas(poster, Modifier.fillMaxSize()) },
                    )
                    .clip(RoundedCornerShape(10.dp))
            ) {
                SceneIllustrationCanvas(poster, Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
private fun MusicAlbumTriggerCard(
    poster: ShowcasePoster,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    LiquidGroupBox(
        modifier = modifier,
        cornerRadius = 18.dp,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(12.dp)),
            ) {
                SceneIllustrationCanvas(poster, Modifier.fillMaxSize())
                // Vinyl disc ring accent
                Canvas(Modifier.fillMaxSize()) {
                    val c = Offset(size.width * 0.5f, size.height * 0.5f)
                    drawCircle(Color.Black.copy(alpha = 0.24f), radius = size.minDimension * 0.34f, center = c)
                    drawCircle(Color.White.copy(alpha = 0.28f), radius = size.minDimension * 0.34f, center = c, style = Stroke(width = 1.5f * density))
                    drawCircle(poster.accent.copy(alpha = 0.90f), radius = size.minDimension * 0.11f, center = c)
                    drawCircle(Color.Black.copy(alpha = 0.7f), radius = size.minDimension * 0.035f, center = c)
                }
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.92f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("▶", color = poster.color, fontSize = 10.sp)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(poster.title, color = colors.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${poster.albumArtist} · ${poster.trackDuration}", color = colors.onSurfaceVariant, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
internal fun FilmBackdropArtwork(
    poster: ShowcasePoster,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        SceneIllustrationCanvas(poster, Modifier.fillMaxSize())
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.65f)))
                )
        )
        // Acoustic waveform bars
        Canvas(Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 22.dp)) {
            val count = 28
            val gap = size.width / count
            for (i in 0 until count) {
                val amp = (0.28f + 0.52f * kotlin.math.abs(sin((i * 0.55f + poster.id.length).toDouble()).toFloat()))
                val barH = size.height * 0.45f * amp
                val x = i * gap + gap * 0.25f
                val y = (size.height - barH) * 0.5f
                drawRoundRect(
                    color = lerp(Color.White, poster.accent, i / count.toFloat()).copy(alpha = 0.85f),
                    topLeft = Offset(x, y),
                    size = Size(gap * 0.45f, barH),
                    cornerRadius = CornerRadius(4f * density),
                )
            }
        }
        Column(Modifier.align(Alignment.BottomStart).padding(18.dp)) {
            Text(poster.title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("${poster.albumArtist}  •  ${poster.trackDuration}", color = Color.White.copy(alpha = 0.84f), fontSize = 13.sp)
        }
    }
}

@Composable
internal fun IosZoomGallerySection(
    l: Language,
    onOpenPoster: (index: Int, sourceId: String) -> Unit,
    onOpenStill: (index: Int, sourceId: String) -> Unit,
    onOpenFilm: (index: Int, sourceId: String) -> Unit,
    onOpenBackdropGallery: () -> Unit,
) {
    // Scene 1: Photo Library Grid -> Fullscreen Viewer (dynamic landing)
    Caption(l("场景 1 · 相册照片 → 全屏浏览（翻页动态落回）", "Scene 1 · Photo Library (Dynamic Landing)", "シーン1・写真ライブラリ", "장면 1 · 사진 라이브러리"))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .excludeSwipeBack()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        showcasePosters.forEachIndexed { idx, poster ->
            val srcId = "poster_${poster.id}"
            PosterArtwork(
                poster = poster,
                modifier = Modifier
                    .width(126.dp)
                    .height(172.dp)
                    .opalusMatchedTransitionSource(
                        id = srcId,
                        cornerRadius = 16.dp,
                        containerColor = poster.color,
                        flightContent = { PosterArtwork(poster, Modifier.fillMaxSize()) },
                    )
                    .clip(RoundedCornerShape(16.dp))
                    .opalusTransitionClickable { onOpenPoster(idx, srcId) },
            )
        }
    }

    // Scene 2: Editorial Article Cards -> Reader View (alignmentRect)
    Caption(l("场景 2 · 精选文章卡片 → 图文阅读（alignmentRect 对齐）", "Scene 2 · Editorial Story (Aligned Art)", "シーン2・記事カード整列", "장면 2 · 기사 카드 정렬"))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .excludeSwipeBack()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        showcasePosters.forEachIndexed { idx, poster ->
            val srcId = "still_${poster.id}"
            EditorialTriggerCard(
                poster = poster,
                sourceId = srcId,
                modifier = Modifier
                    .width(206.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .opalusTransitionClickable { onOpenStill(idx, srcId) },
            )
        }
    }

    // Scene 3: Music Album Cards -> Now Playing Player (cover-to-waveform crossfade)
    Caption(l("场景 3 · 音乐专辑卡片 → 正在播放（封面交叉淡化）", "Scene 3 · Music Album to Now Playing", "シーン3・アルバム再生", "장면 3 · 앨범 재생 화면"))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .excludeSwipeBack()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        showcasePosters.forEachIndexed { idx, poster ->
            val srcId = "film_${poster.id}"
            MusicAlbumTriggerCard(
                poster = poster,
                modifier = Modifier
                    .width(148.dp)
                    .opalusMatchedTransitionSource(
                        id = srcId,
                        cornerRadius = 18.dp,
                        containerColor = poster.color,
                        flightContent = { MusicAlbumTriggerCard(poster, Modifier.fillMaxSize()) },
                    )
                    .clip(RoundedCornerShape(18.dp))
                    .opalusTransitionClickable { onOpenFilm(idx, srcId) },
            )
        }
    }

    // Scene 4: Immersive Weather Dashboard Trigger (0.914x covered recede)
    Caption(l("场景 4 · 天气星云仪表盘（0.914x 底层纵深退让）", "Scene 4 · Weather Backdrop (0.914x Recede)", "シーン4・天気ダッシュボード", "장면 4 · 날씨 대시보드"))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF141B3A), Color(0xFF263B70), Color(0xFF1D4E68))
                )
            )
            .excludeSwipeBack()
            .clickable { onOpenBackdropGallery() }
            .padding(horizontal = 18.dp, vertical = 16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                Text(
                    l("全球城市实况天气", "World Weather Deck", "世界の天気デッキ", "세계 날씨 대시보드"),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    l("打开沉浸星空画布，点击城市卡片观察底层 0.914x 退让与 15% 暗化", "Open atmospheric canvas to inspect 0.914x covered-page recede", "背景が0.914xに縮小する演出を確認", "배경 0.914x 축소 연출 확인"),
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 12.sp,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text("16°", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Light)
                Text("Tokyo", color = Color(0xFF93C5FD), fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
internal fun IosPosterDetailScreen(
    routeId: Int = 0,
    initialIndex: Int,
    sourcePrefix: String,
    language: Language,
    onOpenAnother: (index: Int, sourceId: String) -> Unit,
    onBack: () -> Unit,
) {
    val l = language
    val colors = MaterialTheme.colorScheme
    val zoomDest = LocalOpalusZoomDestination.current
    var currentIndex by rememberSaveable { mutableIntStateOf(initialIndex.coerceIn(0, showcasePosters.lastIndex)) }
    val poster = showcasePosters[currentIndex]
    val nestedSourceId = "poster_nested_${routeId}_${poster.id}"

    // Dynamically update landing source card whenever the user switches photos!
    LaunchedEffect(currentIndex, sourcePrefix) {
        zoomDest?.sourceId = "${sourcePrefix}_${poster.id}"
    }

    Column(
        Modifier.fillMaxSize().background(colors.background),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.widthIn(max = 680.dp).fillMaxWidth().height(76.dp).padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center,
        ) {
            LiquidIconButton(
                onBack,
                Modifier.align(Alignment.CenterStart).excludeSwipeBack()
                    .semantics { contentDescription = l("返回", "Back", "戻る", "뒤로") },
            ) { Chevron(reverse = true) }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(poster.subtitle, color = colors.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                Text("${poster.location} · ${poster.cameraTag}", color = colors.onSurfaceVariant, fontSize = 11.sp)
            }
        }
        Column(
            Modifier.widthIn(max = 680.dp).fillMaxWidth().weight(1f)
                .verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
        ) {
            PosterArtwork(
                poster = poster,
                showCameraBadge = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .opalusMatchedTransitionSource(
                        id = nestedSourceId,
                        cornerRadius = 20.dp,
                        containerColor = poster.color,
                        flightContent = { PosterArtwork(poster, showCameraBadge = true, modifier = Modifier.fillMaxSize()) },
                    )
                    .clip(RoundedCornerShape(20.dp))
                    .excludeSwipeBack()
                    .clickable { onOpenAnother(currentIndex, nestedSourceId) },
            )
            Spacer(Modifier.height(14.dp))
            // Filmstrip switcher so user can jump directly to any photo and watch landing retarget
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .excludeSwipeBack(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                showcasePosters.forEachIndexed { idx, item ->
                    val selected = idx == currentIndex
                    Box(
                        modifier = Modifier
                            .size(width = 68.dp, height = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(
                                width = if (selected) 2.5.dp else 0.dp,
                                color = if (selected) colors.primary else Color.Transparent,
                                shape = RoundedCornerShape(10.dp),
                            )
                            .clickable { currentIndex = idx },
                    ) {
                        SceneIllustrationCanvas(item, Modifier.fillMaxSize())
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth().excludeSwipeBack(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                LiquidButton(
                    onClick = { currentIndex = (currentIndex - 1 + showcasePosters.size) % showcasePosters.size },
                    modifier = Modifier.weight(1f),
                    style = LiquidButtonStyle.Secondary,
                ) { Text(l("上一张", "Prev", "前へ", "이전")) }
                LiquidButton(
                    onClick = { currentIndex = (currentIndex + 1) % showcasePosters.size },
                    modifier = Modifier.weight(1f),
                    style = LiquidButtonStyle.Secondary,
                ) { Text(l("下一张", "Next", "次へ", "다음")) }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                l(
                    "切换任意照片后，通过下拉拖拽（滚动顶部无缝衔接）、右滑返回或双指捏合关闭，卡片会动态精准飞回当前选中照片的位置。",
                    "Pick any photo above, then dismiss via downward pan, right swipe, or two-finger pinch to land directly back on the active thumbnail.",
                    "写真を選んで下スワイプ・右スワイプ・ピンチで閉じると、選択中のサムネイル位置へ戻ります。",
                    "사진을 선택한 뒤 아래로 끌기, 오른쪽 스와이프, 두 손가락 핀치로 닫으면 해당 썸네일로 복귀합니다."
                ),
                color = colors.onSurfaceVariant,
                fontSize = 13.sp,
            )
            Spacer(Modifier.height(14.dp))
            LiquidButton(
                onClick = { onOpenAnother(currentIndex, nestedSourceId) },
                modifier = Modifier.fillMaxWidth().excludeSwipeBack(),
                style = LiquidButtonStyle.GlassProminent,
            ) { Text(l("点击图片或此处继续叠加一层 Zoom", "Tap Photo or Here to Stack Zoom", "写真タップでもう1層重ねる", "사진 탭으로 줌 레이어 추가")) }
            Spacer(Modifier.height(36.dp))
        }
    }
}

@Composable
internal fun IosStillDetailScreen(
    routeId: Int = 0,
    posterIndex: Int,
    language: Language,
    onOpenAnother: (sourceId: String) -> Unit,
    onBack: () -> Unit,
) {
    val l = language
    val colors = MaterialTheme.colorScheme
    val poster = showcasePosters[posterIndex.coerceIn(0, showcasePosters.lastIndex)]
    val nestedSourceId = "still_nested_${routeId}_${poster.id}"

    Column(
        Modifier.fillMaxSize().background(colors.background),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.widthIn(max = 680.dp).fillMaxWidth().height(76.dp).padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center,
        ) {
            LiquidIconButton(
                onBack,
                Modifier.align(Alignment.CenterStart).excludeSwipeBack()
                    .semantics { contentDescription = l("返回", "Back", "戻る", "뒤로") },
            ) { Chevron(reverse = true) }
            Text(poster.articleTag, color = colors.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
        }
        Column(
            Modifier.widthIn(max = 680.dp).fillMaxWidth().weight(1f)
                .verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
        ) {
            LiquidBadge(
                text = "${poster.articleTag} · ${poster.location}",
                tint = poster.color,
            )
            Spacer(Modifier.height(10.dp))
            Text(poster.articleHeadline, color = colors.onSurface, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 32.sp)
            Spacer(Modifier.height(8.dp))
            Text(
                l(
                    "封面画面位于标题与导语下方。通过 Modifier.opalusZoomAlignmentTarget()，缩放飞行会直接对齐下方 16:9 插画区域，返回时文字自然淡出而画面无重影落回。",
                    "The 16:9 illustration sits below the headline and lead paragraph; Modifier.opalusZoomAlignmentTarget() aligns the flight directly to the artwork.",
                    "タイトルの下にある16:9イラストへ直接ズーム整列します。",
                    "제목 아래의 16:9 일러스트로 줌 전환을 직접 정렬합니다."
                ),
                color = colors.onSurfaceVariant,
                fontSize = 14.sp,
            )
            Spacer(Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .opalusZoomAlignmentTarget()
                    .opalusMatchedTransitionSource(
                        id = nestedSourceId,
                        cornerRadius = 16.dp,
                        containerColor = poster.color,
                        flightContent = { SceneIllustrationCanvas(poster, Modifier.fillMaxSize()) },
                    )
                    .clip(RoundedCornerShape(16.dp))
                    .excludeSwipeBack()
                    .clickable { onOpenAnother(nestedSourceId) },
            ) {
                SceneIllustrationCanvas(poster, Modifier.fillMaxSize())
            }
            Spacer(Modifier.height(16.dp))
            LiquidButton(
                onClick = { onOpenAnother(nestedSourceId) },
                modifier = Modifier.fillMaxWidth().excludeSwipeBack(),
                style = LiquidButtonStyle.GlassProminent,
            ) { Text(l("点击插画或此处继续叠加一层", "Tap Art or Here to Stack Layer", "イラストタップでもう1層重ねる", "일러스트 탭으로 레이어 추가")) }
            Spacer(Modifier.height(36.dp))
        }
    }
}

@Composable
internal fun IosFilmDetailScreen(
    routeId: Int = 0,
    posterIndex: Int,
    language: Language,
    onOpenAnother: (sourceId: String) -> Unit,
    onBack: () -> Unit,
) {
    val l = language
    val colors = MaterialTheme.colorScheme
    val poster = showcasePosters[posterIndex.coerceIn(0, showcasePosters.lastIndex)]
    val nestedSourceId = "film_nested_${routeId}_${poster.id}"

    Column(
        Modifier.fillMaxSize().background(colors.background),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.widthIn(max = 680.dp).fillMaxWidth().height(76.dp).padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center,
        ) {
            LiquidIconButton(
                onBack,
                Modifier.align(Alignment.CenterStart).excludeSwipeBack()
                    .semantics { contentDescription = l("返回", "Back", "戻る", "뒤로") },
            ) { Chevron(reverse = true) }
            Text(l("正在播放", "Now Playing", "再生中", "지금 재생 중"), color = colors.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
        }
        Column(
            Modifier.widthIn(max = 680.dp).fillMaxWidth().weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            FilmBackdropArtwork(
                poster = poster,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .opalusMatchedTransitionSource(
                        id = nestedSourceId,
                        cornerRadius = 0.dp,
                        containerColor = poster.color,
                        flightContent = { FilmBackdropArtwork(poster, Modifier.fillMaxSize()) },
                    )
                    .excludeSwipeBack()
                    .clickable { onOpenAnother(nestedSourceId) },
            )
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    l(
                        "播放页顶部是宽幅声波视觉头部，而源卡片是方形黑胶专辑封面。关闭时整页平滑缩放并在飞行过程中与原专辑封面自然交叉淡化。",
                        "This Now Playing header uses a wide waveform banner instead of the square album cover; dismissing smoothly cross-fades back into the album card.",
                        "再生画面のワイドヘッダーから元のアルバムカードへ滑らかにクロスフェードします。",
                        "재생 화면의 와이드 헤더에서 원래 앨범 카드로 자연스럽게 크로스페이드되며 복귀합니다."
                    ),
                    color = colors.onSurfaceVariant,
                    fontSize = 14.sp,
                )
                // Playback progress & tracklist (LiquidProgressView + LiquidList)
                LiquidProgressView(
                    progress = 0.38f,
                    tint = poster.color,
                    trackHeight = 5.dp,
                    modifier = Modifier.fillMaxWidth(),
                )
                LiquidList(
                    modifier = Modifier.excludeSwipeBack(),
                    rows = listOf(
                        LiquidListRow(
                            title = "01 · ${poster.title}",
                            subtitle = poster.albumArtist,
                            valueText = poster.trackDuration,
                            selected = true,
                        ),
                        LiquidListRow(
                            title = "02 · ${poster.subtitle} (Ambient)",
                            subtitle = poster.albumArtist,
                            valueText = "04:15",
                        ),
                        LiquidListRow(
                            title = "03 · ${poster.location} Nocturne",
                            subtitle = poster.albumArtist,
                            valueText = "05:16",
                        ),
                    ),
                )
                LiquidButton(
                    onClick = { onOpenAnother(nestedSourceId) },
                    modifier = Modifier.fillMaxWidth().excludeSwipeBack(),
                    style = LiquidButtonStyle.GlassProminent,
                ) { Text(l("点击封面或此处继续叠加一层", "Tap Banner or Here to Stack Layer", "バナータップでもう1層重ねる", "배너 탭으로 레이어 추가")) }
                Spacer(Modifier.height(36.dp))
            }
        }
    }
}

@Composable
private fun WeatherCityWidgetCard(
    poster: ShowcasePoster,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp)),
    ) {
        SceneIllustrationCanvas(poster, Modifier.fillMaxSize())
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.20f), Color.Black.copy(alpha = 0.56f)))
                )
        )
        Column(
            Modifier.fillMaxSize().padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Column {
                    Text(poster.location, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(poster.subtitle, color = Color.White.copy(alpha = 0.78f), fontSize = 11.sp)
                }
                Text(poster.tempLabel, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Light)
            }
            Text(poster.weatherDesc, color = Color.White.copy(alpha = 0.90f), fontSize = 11.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
internal fun IosBackdropGalleryScreen(
    language: Language,
    onOpenPoster: (index: Int, sourceId: String) -> Unit,
    onBack: () -> Unit,
) {
    val l = language
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0E142D), Color(0xFF1F2F5C), Color(0xFF111D2E))
                )
            ),
    ) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.widthIn(max = 760.dp).fillMaxWidth().height(76.dp), contentAlignment = Alignment.Center) {
                LiquidIconButton(
                    onBack,
                    Modifier.align(Alignment.CenterStart).excludeSwipeBack()
                        .semantics { contentDescription = l("返回", "Back", "戻る", "뒤로") },
                ) { Chevron(reverse = true) }
                Text(
                    l("全球城市天气", "World Weather", "世界の天気", "세계 날씨"),
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                )
            }
            Column(
                Modifier.widthIn(max = 760.dp).fillMaxWidth().weight(1f)
                    .verticalScroll(rememberScrollState()),
            ) {
                Spacer(Modifier.height(16.dp))
                Text(
                    l("沉浸式背景退让演示", "Covered backdrop recedes smoothly", "背景が滑らかに縮小", "배경이 부드럽게 후퇴"),
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    l(
                        "点击下方任意城市天气微件卡片打开详情，可清晰观察本页星空画布同步缩放至 0.914x，手势拖拽时保持冻结，落位后独立临界阻尼回弹。",
                        "Tap any city weather card below to watch this starry canvas recede to 0.914x, hold during gestures, and return independently on commit.",
                        "下の天気カードをタップすると背景が0.914xに縮小し、ジェスチャー中は保持されます。",
                        "아래 날씨 카드를 눌러 배경이 0.914x로 축소되고 독립적으로 복귀하는 모습을 확인하세요."
                    ),
                    color = Color.White.copy(alpha = 0.80f),
                    fontSize = 13.sp,
                )
                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .excludeSwipeBack(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    showcasePosters.forEachIndexed { idx, poster ->
                        val srcId = "backdrop_${poster.id}"
                        WeatherCityWidgetCard(
                            poster = poster,
                            modifier = Modifier
                                .width(156.dp)
                                .height(186.dp)
                                .opalusMatchedTransitionSource(
                                    id = srcId,
                                    cornerRadius = 18.dp,
                                    containerColor = poster.color,
                                    flightContent = { WeatherCityWidgetCard(poster, Modifier.fillMaxSize()) },
                                )
                                .opalusTransitionClickable { onOpenPoster(idx, srcId) },
                        )
                    }
                }
                Spacer(Modifier.height(48.dp))
            }
        }
    }
}
