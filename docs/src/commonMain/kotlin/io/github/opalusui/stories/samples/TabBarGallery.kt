package io.github.opalusui.stories

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.backdrops.emptyBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import io.github.opalusui.opalus.ui.liquid.LiquidTabBar
import io.github.opalusui.opalus.ui.liquid.LiquidTabBarDefaults
import io.github.opalusui.opalus.ui.liquid.LiquidTabBarDimensions
import io.github.opalusui.opalus.ui.liquid.LiquidTabBarOptics
import io.github.opalusui.opalus.ui.liquid.LiquidTabBarPhysics
import io.github.opalusui.opalus.ui.liquid.LiquidTabItem
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidRenderQuality

@Composable
internal fun TabBarGallery(
    isDarkTheme: Boolean, isMobile: Boolean,
    optics: LiquidTabBarOptics = LiquidTabBarDefaults.optics(isDark = isDarkTheme),
    physics: LiquidTabBarPhysics = LiquidTabBarDefaults.physics(),
    dimensions: LiquidTabBarDimensions = LiquidTabBarDefaults.dimensions()
) {
    var selectedTab1 by remember { mutableStateOf(0) }
    val tabs1 = remember { listOf("Home", "Explore", "Favorites", "Profile") }
    val playgroundBackdrop = if (LocalLiquidRenderQuality.current.usesBackdrop) rememberLayerBackdrop() else null
    DisableSelection {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isMobile) 400.dp else 480.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(20.dp))
                .background(if (isDarkTheme) Color(0xFF0B0F17) else Color(0xFFF1F5F9))
        ) {
            // Bound the recording layer to the fixed viewport. This
            // keeps the WASM offscreen surface independent of the
            // scrollable gallery's content extent.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (playgroundBackdrop != null) Modifier.layerBackdrop(playgroundBackdrop) else Modifier)
            ) {
                // 1. Long Scrollable Reference Gallery
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                ArtworkTile(
                    tag = "SPECTRUM I",
                    title = "PACIFIC SUNSET GRADIENT",
                    description = "High-contrast radial warmth for optical meniscus testing",
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFFFF512F), Color(0xFFDD2476), Color(0xFFFF9900))
                    )
                )

                ArtworkTile(
                    tag = "SPECTRUM II",
                    title = "CYBER NEON AURORA",
                    description = "Electric cyan, ultraviolet and vivid fuchsia mesh",
                    brush = Brush.linearGradient(
                        listOf(Color(0xFF00F2FE), Color(0xFF4FACFE), Color(0xFF9B51E0))
                    )
                )

                ArtworkTile(
                    tag = "SPECTRUM III",
                    title = "EMERALD PRISM MATRIX",
                    description = "Deep botanical greens revealing subtle edge dispersion",
                    brush = Brush.radialGradient(
                        listOf(Color(0xFF00B09B), Color(0xFF96C93D), Color(0xFF0B1F19))
                    )
                )

                // High frequency typography benchmark
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isDarkTheme) Color(0xFF1E293B) else Color.White)
                        .padding(24.dp)
                ) {
                    Column {
                        Text(
                            text = "3D LENS BENCHMARK PATTERN",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isDarkTheme) Color.White else Color(0xFF0F172A)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Apple HIG specifies a 3D convex lens profile with physical displacement. Notice how text glyphs deform smoothly as the fluid droplet sweeps over them.",
                            fontSize = 12.sp,
                            color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF475569),
                            lineHeight = 18.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(96.dp))
                }
            }

            // 2. Suspended Floating LiquidTabBar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                LiquidTabBar(
                    items = tabs1,
                    selectedTabIndex = { selectedTab1 },
                    onTabSelected = { index, _ -> selectedTab1 = index },
                    backdrop = playgroundBackdrop ?: emptyBackdrop(),
                    colors = LiquidTabBarDefaults.colors(
                        isDark = isDarkTheme,
                        activeItemColor = MaterialTheme.colorScheme.primary,
                        inactiveItemColor = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF334155)
                    ),
                    optics = optics,
                    physics = physics,
                    dimensions = dimensions,
                    modifier = Modifier
                        .widthIn(max = 440.dp)
                        .fillMaxWidth(0.92f),
                    inactiveItem = { _, item ->
                        LiquidTabItem(
                            label = {
                                Text(
                                    text = item,
                                    fontSize = 12.sp,
                                    color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF334155)
                                )
                            }
                        )
                    },
                    activeItem = { _, item ->
                        LiquidTabItem(
                            label = {
                                Text(
                                    text = item,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun ArtworkTile(
    tag: String,
    title: String,
    description: String,
    brush: Brush
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(brush)
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tag,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.85f)
                )
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
            }
            Column {
                Text(
                    text = title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(
                    text = description,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }
    }
}
