package io.github.opalusui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.shapes.Capsule
import io.github.opalusui.opalus.ui.liquid.LiquidMetaballContainer
import io.github.opalusui.opalus.ui.liquid.LiquidMetaballDefaults
import io.github.opalusui.opalus.ui.liquid.LiquidMetaballGroupState
import io.github.opalusui.opalus.ui.liquid.LiquidTabBar
import io.github.opalusui.opalus.ui.liquid.LiquidTabBarDefaults
import io.github.opalusui.opalus.ui.liquid.LiquidTabItem
import io.github.opalusui.opalus.ui.liquid.liquidMetaball
import io.github.opalusui.opalus.ui.liquid.rememberLiquidMetaballGroupState
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidRenderQuality
import io.github.opalusui.opalus.ui.liquid.foundation.ProvideLiquidRenderQuality
import org.jetbrains.skia.Bitmap
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LiquidMetaballRenderSmokeTest {

    @Test
    fun backdropAndTabBarFusionSurviveQualityChanges() {
        var quality by mutableStateOf(LiquidRenderQuality.Liquid)
        lateinit var capturedState: LiquidMetaballGroupState
        val scene = ImageComposeScene(
            width = 640,
            height = 360,
            density = Density(1f)
        ) {
            ProvideLiquidRenderQuality(quality) {
                val backdrop = rememberLayerBackdrop()
                val groupState = rememberLiquidMetaballGroupState(spacing = 24.dp)
                capturedState = groupState
                val tabs = remember { listOf("Home", "Explore", "Library") }

                Box(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .layerBackdrop(backdrop)
                            .background(Color(0xFF1E293B))
                    )
                    LiquidMetaballContainer(
                        state = groupState,
                        backdrop = backdrop,
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LiquidTabBar(
                                items = tabs,
                                selectedTabIndex = { 0 },
                                onTabSelected = { _, _ -> },
                                backdrop = backdrop,
                                modifier = Modifier
                                    .width(300.dp)
                                    .liquidMetaball(
                                        state = groupState,
                                        key = "navTab",
                                        unionId = "dock"
                                    ),
                                inactiveItem = { _, label ->
                                    LiquidTabItem(label = { Text(label) })
                                }
                            )
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .liquidMetaball(
                                        state = groupState,
                                        key = "searchOrb",
                                        unionId = "dock",
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("S")
                            }
                        }
                    }
                }
            }
        }
        try {
            val img1 = scene.render(16_000_000L)
            assertEquals(640, img1.width)
            assertEquals(360, img1.height)
            // 第二帧确保 ModifierLocal 绑定与宿主回流层稳定完成
            val img2 = scene.render(32_000_000L)
            assertEquals(640, img2.width)

            assertEquals(2, capturedState.activeDropletCount)
            assertEquals(1, capturedState.clusterCount)
            assertTrue(capturedState.mergeProgress("navTab", "searchOrb") > 0.5f)
            assertTrue(capturedState.isMerged("navTab", "searchOrb"))

            val originalGroup = capturedState
            var time = 32_000_000L
            for (tier in listOf(LiquidRenderQuality.Frosted, LiquidRenderQuality.Solid, LiquidRenderQuality.Liquid)) {
                quality = tier
                repeat(3) {
                    time += 16_000_000L
                    scene.render(time).close()
                }
                assertTrue(originalGroup === capturedState)
                assertEquals(if (tier == LiquidRenderQuality.Liquid) 2 else 0, capturedState.activeDropletCount, tier.name)
                assertEquals(tier == LiquidRenderQuality.Liquid, capturedState.isMerged("navTab", "searchOrb"), tier.name)
            }
        } finally {
            scene.close()
        }
    }

    @Test
    fun standaloneMetaballAndDemoPageRenderCleanly() {
        lateinit var capturedState: LiquidMetaballGroupState
        val standaloneScene = ImageComposeScene(
            width = 480,
            height = 320,
            density = Density(1f)
        ) {
            MaterialTheme {
                val groupState = rememberLiquidMetaballGroupState(spacing = 28.dp)
                capturedState = groupState
                LiquidMetaballContainer(
                    state = groupState,
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .liquidMetaball(groupState, key = "a", shape = CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .size(90.dp, 50.dp)
                                .liquidMetaball(groupState, key = "b", shape = Capsule())
                        )
                    }
                }
            }
        }
        try {
            val img = standaloneScene.render(16_000_000L)
            assertEquals(480, img.width)
            assertEquals(320, img.height)
            assertEquals(2, capturedState.activeDropletCount)
            assertEquals(1, capturedState.clusterCount)
            assertTrue(capturedState.mergeProgress("a", "b") > 0.5f)

            // 验证两图形中间空白间隙 (x=225, y=160) 确实生成了可见的液桥像素，而远端 (20,20) 保持全透明
            val bmp = Bitmap.makeFromImage(img)
            val bridgeAlpha = bmp.getAlphaf(225, 160)
            val farAlpha = bmp.getAlphaf(20, 20)
            assertTrue(bridgeAlpha > 0.1f, "Expected liquid bridge alpha > 0.1f at gap midpoint, was $bridgeAlpha")
            assertEquals(0f, farAlpha, absoluteTolerance = 0.01f)
        } finally {
            standaloneScene.close()
        }

        // 验证同心重叠时法线夹角门控不会导致外围明显鼓包膨胀
        val stackedScene = ImageComposeScene(
            width = 240,
            height = 240,
            density = Density(1f)
        ) {
            MaterialTheme {
                val groupState = rememberLiquidMetaballGroupState(spacing = 32.dp)
                LiquidMetaballContainer(
                    state = groupState,
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .liquidMetaball(groupState, key = "s1", shape = CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .liquidMetaball(groupState, key = "s2", shape = CircleShape)
                    )
                }
            }
        }
        try {
            val stackedImg = stackedScene.render(16_000_000L)
            val stackedBmp = Bitmap.makeFromImage(stackedImg)
            // 圆心在 (120, 120)，半径 30；上方 7px 处 y=83 不应因重叠出现实体玻璃膨胀
            val topOutsideAlpha = stackedBmp.getAlphaf(120, 83)
            assertTrue(topOutsideAlpha < 0.08f, "Expected anti-bloat top outside alpha < 0.08f, was $topOutsideAlpha")
        } finally {
            stackedScene.close()
        }

        val demoScene = ImageComposeScene(
            width = 1024,
            height = 900,
            density = Density(1f)
        ) {
            MaterialTheme {
                LiquidMetaballDemoPage(isDarkTheme = true)
            }
        }
        try {
            val img = demoScene.render(16_000_000L)
            assertEquals(1024, img.width)
            assertEquals(900, img.height)
        } finally {
            demoScene.close()
        }
    }

    @Test
    fun disconnectedDropletsHaveZeroEggDeformationAndCloseCapsulesHaveNoVerticalBulge() {
        var gapDp by mutableStateOf(12f)
        lateinit var capturedState: LiquidMetaballGroupState
        val breakScene = ImageComposeScene(
            width = 480,
            height = 320,
            density = Density(1f)
        ) {
            MaterialTheme {
                val optics = remember {
                    LiquidMetaballDefaults.optics(shadowAlpha = 0f)
                }
                val groupState = rememberLiquidMetaballGroupState(
                    spacing = 28.dp,
                    optics = optics
                )
                capturedState = groupState
                LiquidMetaballContainer(
                    state = groupState,
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(gapDp.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .liquidMetaball(groupState, key = "d1", shape = CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .liquidMetaball(groupState, key = "d2", shape = CircleShape)
                        )
                    }
                }
            }
        }
        try {
            // 先在 gap=12dp 连通融合
            val mergedImg = breakScene.render(16_000_000L)
            assertEquals(1, capturedState.clusterCount)
            assertTrue(capturedState.isMerged("d1", "d2"))
            val mergedBmp = Bitmap.makeFromImage(mergedImg)
            assertTrue(mergedBmp.getAlphaf(240, 160) > 0.2f, "Expected fused bridge at midpoint")

            // 拉开到 gap=32dp (> spacing 28dp) 后：先经过短暂表面张力回弹，动画结束后分为 2 个独立簇且无尖蛋形变凸起
            gapDp = 32f
            breakScene.render(32_000_000L)
            Thread.sleep(320L)
            val brokenImg = breakScene.render(360_000_000L)
            assertEquals(2, capturedState.clusterCount)
            assertFalse(capturedState.isMerged("d1", "d2"))

            val brokenBmp = Bitmap.makeFromImage(brokenImg)
            // 总宽 = 60 + 32 + 60 = 152 -> left=[164..224], right=[256..316]
            val outerLeftAlpha = brokenBmp.getAlphaf(161, 160)
            val facingLeftOutsideAlpha = brokenBmp.getAlphaf(227, 160)
            val midpointAlpha = brokenBmp.getAlphaf(240, 160)
            val facingRightOutsideAlpha = brokenBmp.getAlphaf(253, 160)
            assertTrue(
                outerLeftAlpha < 0.02f && facingLeftOutsideAlpha < 0.02f &&
                    midpointAlpha < 0.01f && facingRightOutsideAlpha < 0.02f,
                "Expected zero egg-tip protrusion after recoil settles, alphas=($outerLeftAlpha, $facingLeftOutsideAlpha, $midpointAlpha, $facingRightOutsideAlpha)"
            )
        } finally {
            breakScene.close()
        }

        // 验证不等高胶囊与圆角矩形 (Cyan 92x48 RoundedCorner(16dp) + Alpha Pill 124x56 Capsule) 横向邻近时顶部无波浪耳朵凸起
        val unequalScene = ImageComposeScene(
            width = 480,
            height = 320,
            density = Density(1f)
        ) {
            MaterialTheme {
                val optics = remember {
                    LiquidMetaballDefaults.optics(shadowAlpha = 0f)
                }
                val groupState = rememberLiquidMetaballGroupState(
                    spacing = 28.dp,
                    optics = optics
                )
                LiquidMetaballContainer(
                    state = groupState,
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 92.dp, height = 48.dp)
                                .liquidMetaball(groupState, key = "cyan", shape = RoundedCornerShape(16.dp))
                        )
                        Box(
                            modifier = Modifier
                                .size(width = 124.dp, height = 56.dp)
                                .liquidMetaball(groupState, key = "pill", shape = Capsule())
                        )
                    }
                }
            }
        }
        try {
            val unequalImg = unequalScene.render(16_000_000L)
            val unequalBmp = Bitmap.makeFromImage(unequalImg)
            // 总宽 = 92 + 4 + 124 = 220 -> cyan=[130..222], height=48 -> top=136; pill=[226..350]
            // 检查 cyan 顶部右侧肩部上方 y=133 (高出 cyan 自身高度 3px) 不得出现波浪式“耳朵”上凸
            for (x in 190..222) {
                val earAlpha = unequalBmp.getAlphaf(x, 133)
                assertTrue(
                    earAlpha < 0.05f,
                    "Expected smooth tangential bridge without corner ear bump above cyan at x=$x, alpha=$earAlpha"
                )
            }
        } finally {
            unequalScene.close()
        }

        // 验证双胶囊近距离融合 (gap=2dp, 高度 58dp -> y=131..189) 在接缝上下切线外 (y=130 / y=190) 不会出现向上/下鼓包
        val capsuleScene = ImageComposeScene(
            width = 480,
            height = 320,
            density = Density(1f)
        ) {
            MaterialTheme {
                val optics = remember {
                    LiquidMetaballDefaults.optics(shadowAlpha = 0f)
                }
                val groupState = rememberLiquidMetaballGroupState(
                    spacing = 28.dp,
                    optics = optics
                )
                LiquidMetaballContainer(
                    state = groupState,
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 160.dp, height = 58.dp)
                                .liquidMetaball(groupState, key = "bar", shape = Capsule())
                        )
                        Box(
                            modifier = Modifier
                                .size(width = 58.dp, height = 58.dp)
                                .liquidMetaball(groupState, key = "orb", shape = CircleShape)
                        )
                    }
                }
            }
        }
        try {
            val capsuleImg = capsuleScene.render(16_000_000L)
            val capsuleBmp = Bitmap.makeFromImage(capsuleImg)
            // 总宽 = 160 + 2 + 58 = 220 -> bar=[130..290], gap=[290..292], orb=[292..350]; 高度 58 -> y=[131..189]
            assertTrue(capsuleBmp.getAlphaf(291, 160) > 0.35f, "Expected solid bridge at capsule gap center")
            for (x in 275..310) {
                val aboveAlpha = capsuleBmp.getAlphaf(x, 129)
                val belowAlpha = capsuleBmp.getAlphaf(x, 191)
                assertTrue(
                    aboveAlpha < 0.05f && belowAlpha < 0.05f,
                    "Expected no vertical bulge outside 58dp envelope at x=$x, above=$aboveAlpha below=$belowAlpha"
                )
            }
        } finally {
            capsuleScene.close()
        }
    }

    @Test
    fun threeDropletPocketFillsWithoutVoronoiTearAndSaddleRimHasNoWhiteFang() {
        lateinit var triState: LiquidMetaballGroupState
        val triScene = ImageComposeScene(
            width = 420,
            height = 300,
            density = Density(1f)
        ) {
            MaterialTheme {
                val colors = remember { LiquidMetaballDefaults.colors(isDark = true) }
                val optics = remember {
                    LiquidMetaballDefaults.optics(isDark = true, shadowAlpha = 0f)
                }
                val groupState = rememberLiquidMetaballGroupState(
                    spacing = 28.dp,
                    colors = colors,
                    optics = optics
                )
                triState = groupState
                LiquidMetaballContainer(
                    state = groupState,
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Drop: center=(170, 128), size=64x64 -> [138..202] x [96..160]
                    Box(
                        modifier = Modifier
                            .offset(x = 138.dp, y = 96.dp)
                            .size(64.dp)
                            .liquidMetaball(groupState, key = "drop", shape = CircleShape)
                    )
                    // Cyan: center=(258, 124), size=92x48 -> [212..304] x [100..148]
                    Box(
                        modifier = Modifier
                            .offset(x = 212.dp, y = 100.dp)
                            .size(width = 92.dp, height = 48.dp)
                            .liquidMetaball(
                                state = groupState,
                                key = "cyan",
                                shape = RoundedCornerShape(16.dp),
                                tint = Color(0xFF0EA5E9).copy(alpha = 0.34f)
                            )
                    )
                    // Alpha Pill: center=(232, 184), size=124x56 -> [170..294] x [156..212]
                    Box(
                        modifier = Modifier
                            .offset(x = 170.dp, y = 156.dp)
                            .size(width = 124.dp, height = 56.dp)
                            .liquidMetaball(groupState, key = "pill", shape = Capsule())
                    )
                }
            }
        }
        try {
            val triImg = triScene.render(16_000_000L)
            assertEquals(1, triState.clusterCount)
            val triBmp = Bitmap.makeFromImage(triImg)
            // 三球围合中心三角口袋区域 (204..216, 148..155) 必须被连续液体平滑填充，无 Voronoi 撕裂空洞
            for (x in 205..215 step 2) {
                for (y in 148..154 step 2) {
                    val pocketAlpha = triBmp.getAlphaf(x, y)
                    assertTrue(
                        pocketAlpha > 0.25f,
                        "Expected 3-droplet central pocket filled smoothly without tear hole at ($x,$y), alpha=$pocketAlpha"
                    )
                }
            }
        } finally {
            triScene.close()
        }

        // 验证双球拉伸液桥鞍点中心不会因梯度抵消出现白色边缘高光向内三角刺入
        val neckScene = ImageComposeScene(
            width = 480,
            height = 320,
            density = Density(1f)
        ) {
            MaterialTheme {
                val colors = remember { LiquidMetaballDefaults.colors(isDark = true) }
                val optics = remember {
                    LiquidMetaballDefaults.optics(
                        isDark = true,
                        shadowAlpha = 0f,
                        highlightAlpha = 0.85f
                    )
                }
                val groupState = rememberLiquidMetaballGroupState(
                    spacing = 28.dp,
                    colors = colors,
                    optics = optics
                )
                LiquidMetaballContainer(
                    state = groupState,
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .liquidMetaball(groupState, key = "drop", shape = CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .size(width = 92.dp, height = 48.dp)
                                .liquidMetaball(
                                    state = groupState,
                                    key = "cyan",
                                    shape = RoundedCornerShape(16.dp)
                                )
                        )
                    }
                }
            }
        }
        try {
            val neckImg = neckScene.render(16_000_000L)
            val neckBmp = Bitmap.makeFromImage(neckImg)
            // 总宽 = 64 + 14 + 92 = 170 -> drop=[155..219], gap=[219..233], mid=(226, 160)
            val midAlpha = neckBmp.getAlphaf(226, 160)
            assertTrue(midAlpha > 0.25f, "Expected connected bridge at gap=14dp, alpha=$midAlpha")
            val argb = neckBmp.getColor(226, 160)
            val red = (argb shr 16) and 0xFF
            assertTrue(
                red < 90,
                "Expected dark glass interior at bridge saddle center without white rim highlight bleed, red=$red"
            )
        } finally {
            neckScene.close()
        }
    }

    @Test
    fun adaptiveLuminanceAdaptsGlassSurfaceToBrightAndDarkBackdrops() {
        assertTrue(LiquidTabBarDefaults.optics().adaptiveLuminance)
        assertTrue(LiquidMetaballDefaults.optics().adaptiveLuminance)

        fun renderDropletCenterLuma(bgColor: Color, adaptive: Boolean): Int {
            val scene = ImageComposeScene(width = 200, height = 200, density = Density(1f)) {
                MaterialTheme {
                    val backdrop = rememberLayerBackdrop()
                    val groupState = rememberLiquidMetaballGroupState(
                        spacing = 24.dp,
                        colors = LiquidMetaballDefaults.colors(isDark = true),
                        optics = LiquidMetaballDefaults.optics(
                            isDark = true,
                            adaptiveLuminance = adaptive,
                            shadowAlpha = 0f
                        )
                    )
                    Box(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .layerBackdrop(backdrop)
                                .background(bgColor)
                        )
                        LiquidMetaballContainer(
                            state = groupState,
                            backdrop = backdrop,
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .liquidMetaball(groupState, key = "orb", shape = CircleShape)
                            )
                        }
                    }
                }
            }
            return try {
                scene.render(16_000_000L)
                val img = scene.render(32_000_000L)
                val bmp = Bitmap.makeFromImage(img)
                val c = bmp.getColor(100, 100)
                val r = (c shr 16) and 0xFF
                val g = (c shr 8) and 0xFF
                val b = c and 0xFF
                (r + g + b) / 3
            } finally {
                scene.close()
            }
        }

        val onWhiteAdaptive = renderDropletCenterLuma(Color.White, adaptive = true)
        val onWhiteStatic = renderDropletCenterLuma(Color.White, adaptive = false)
        val onDarkAdaptive = renderDropletCenterLuma(Color(0xFF0A0E17), adaptive = true)

        // 同样传入 dark 配色时，开启明暗自适应在纯白背景下应比关闭时明显更亮通透，且远高于暗背景亮度
        assertTrue(
            onWhiteAdaptive > onWhiteStatic + 30,
            "Expected adaptiveLuminance=true to brighten glass on white backdrop: adaptive=$onWhiteAdaptive vs static=$onWhiteStatic"
        )
        assertTrue(
            onWhiteAdaptive > onDarkAdaptive + 140,
            "Expected strong bright-vs-dark luminance adaptation: white=$onWhiteAdaptive vs dark=$onDarkAdaptive"
        )
    }
}
