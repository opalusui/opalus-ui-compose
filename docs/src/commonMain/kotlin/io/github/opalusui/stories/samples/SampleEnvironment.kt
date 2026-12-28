package io.github.opalusui.stories

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.kyant.backdrop.Backdrop
import io.github.opalusui.i18n.DocsLanguage
import io.github.opalusui.i18n.pick
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassStyle

enum class StoryBackdropPreset(val label: String) {
    VIBRANT("Vibrant"),
    MESH("Mesh"),
    MINIMAL("Minimal"),
    NIGHT("Night");

    fun localizedLabel(lang: DocsLanguage): String = when (this) {
        VIBRANT -> lang.pick("Vibrant", "绚丽", "ビビッド", "비비드")
        MESH -> lang.pick("Mesh", "弥散", "メッシュ", "메시")
        MINIMAL -> lang.pick("Minimal", "极简", "ミニマル", "미니멀")
        NIGHT -> lang.pick("Night", "深空", "ナイト", "나이트")
    }
}

data class StoryEnvironment(
    val isDark: Boolean,
    val accent: Color,
    val reduceTransparency: Boolean,
    val increaseContrast: Boolean,
    val isSolid: Boolean,
    val surfaceStyle: LiquidGlassStyle?,
    val backdrop: Backdrop
)

internal typealias SampleShell = @Composable (String?, @Composable ColumnScope.(StoryEnvironment) -> Unit) -> Unit

@Composable
internal fun StoryWallpaper(
    preset: StoryBackdropPreset,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        when (preset) {
            StoryBackdropPreset.VIBRANT -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF0F172A), Color(0xFF1D4ED8), Color(0xFF7C3AED), Color(0xFFDB2777)),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.50f), Color.Transparent),
                        center = Offset(size.width * 0.22f, size.height * 0.25f),
                        radius = size.minDimension * 0.65f
                    ),
                    radius = size.minDimension * 0.65f,
                    center = Offset(size.width * 0.22f, size.height * 0.25f)
                )
            }
            StoryBackdropPreset.MESH -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF67E8F9), Color(0xFFA78BFA), Color(0xFFF9A8D4), Color(0xFFFDE68A)),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    )
                )
            }
            StoryBackdropPreset.MINIMAL -> {
                if (isDarkTheme) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF111318), Color(0xFF171B24), Color(0xFF13161E))
                        )
                    )
                } else {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFFF1F5F9), Color(0xFFE0ECFF), Color(0xFFFCE7F3))
                        )
                    )
                }
                for (i in 0..8) {
                    val y = size.height * (i / 8f)
                    drawLine(
                        color = if (isDarkTheme) Color.White.copy(alpha = 0.06f) else Color(0xFF64748B).copy(alpha = 0.14f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f
                    )
                }
            }
            StoryBackdropPreset.NIGHT -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF020617), Color(0xFF0F172A), Color(0xFF1E1B4B)),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    )
                )
            }
        }
    }
}

internal enum class StoryPart {
    Menus, Pickers, Editor, Date, Split, Sidebar, Detail, Accessory, Empty, Pages, Swipe, Table, Toast, Links, Tip, Pull,
    Icons, Fusion,
    Chips, Badges,
    Bar, Toolbar, List, Disclosure,
}
