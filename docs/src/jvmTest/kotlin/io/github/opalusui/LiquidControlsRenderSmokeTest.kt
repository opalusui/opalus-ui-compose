package io.github.opalusui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.pointer.PointerButtons
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.scene.ComposeScenePointer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import io.github.opalusui.opalus.ui.liquid.LiquidMetaballContainer
import io.github.opalusui.opalus.ui.liquid.LiquidTabBar
import io.github.opalusui.opalus.ui.liquid.LiquidTabBarDefaults
import io.github.opalusui.opalus.ui.liquid.controls.LiquidAlert
import io.github.opalusui.opalus.ui.liquid.controls.LiquidAlertAction
import io.github.opalusui.opalus.ui.liquid.controls.LiquidBadge
import io.github.opalusui.opalus.ui.liquid.controls.LiquidConfirmationDialog
import io.github.opalusui.opalus.ui.liquid.controls.LiquidDisclosureGroup
import io.github.opalusui.opalus.ui.liquid.controls.LiquidFloatingToolbar
import io.github.opalusui.opalus.ui.liquid.controls.LiquidGauge
import io.github.opalusui.opalus.ui.liquid.controls.LiquidGaugeStyle
import io.github.opalusui.opalus.ui.liquid.controls.LiquidList
import io.github.opalusui.opalus.ui.liquid.controls.LiquidListRow
import io.github.opalusui.opalus.ui.liquid.controls.LiquidNavigationBar
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSecureField
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSheet
import io.github.opalusui.opalus.ui.liquid.controls.LiquidTextField
import io.github.opalusui.opalus.ui.liquid.controls.LiquidToolbarItem
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButton
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButtonRole
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButtonSize
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButtonStyle
import io.github.opalusui.opalus.ui.liquid.controls.LiquidChip
import io.github.opalusui.opalus.ui.liquid.controls.LiquidControlGroup
import io.github.opalusui.opalus.ui.liquid.controls.LiquidIconButton
import io.github.opalusui.opalus.ui.liquid.controls.LiquidMenu
import io.github.opalusui.opalus.ui.liquid.controls.LiquidMenuItem
import io.github.opalusui.opalus.ui.liquid.controls.LiquidPopover
import io.github.opalusui.opalus.ui.liquid.controls.LiquidProgressStyle
import io.github.opalusui.opalus.ui.liquid.controls.LiquidProgressView
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSearchBar
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSegmentedControl
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSlider
import io.github.opalusui.opalus.ui.liquid.controls.LiquidStepper
import io.github.opalusui.opalus.ui.liquid.controls.LiquidToggle
import io.github.opalusui.opalus.ui.liquid.controls.liquidPopoverAnchor
import io.github.opalusui.opalus.ui.liquid.controls.rememberLiquidPopoverAnchor
import io.github.opalusui.opalus.ui.liquid.controls.showLiquidPopover
import io.github.opalusui.opalus.ui.liquid.foundation.ConcentricRoundedShape
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidBackdropBox
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassSurface
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidScrollEdgeStyle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.liquidScrollEdgeEffect
import io.github.opalusui.opalus.ui.liquid.liquidMetaball
import io.github.opalusui.opalus.ui.liquid.rememberLiquidMetaballGroupState
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidRenderQuality
import io.github.opalusui.opalus.ui.surface.SurfaceHost
import io.github.opalusui.opalus.ui.surface.useSurface
import org.jetbrains.skia.Bitmap
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertTrue

class LiquidControlsRenderSmokeTest {

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    private fun ImageComposeScene.sampleRelease(at: Offset, holdFrames: Int, sample: (Bitmap) -> Double): List<Double> {
        var frame = 0L
        fun mouse(pressed: Boolean) {
            sendPointerEvent(
                if (pressed) PointerEventType.Press else PointerEventType.Release,
                listOf(ComposeScenePointer(PointerId(1L), at, pressed = pressed, type = PointerType.Mouse)),
                buttons = PointerButtons(isPrimaryPressed = pressed), timeMillis = frame * 16
            )
        }
        try {
            repeat(5) { render(frame++ * 16_000_000L).close() }
            mouse(true)
            repeat(holdFrames) { render(frame++ * 16_000_000L).close() }
            mouse(false)
            return List(48) {
                render(frame++ * 16_000_000L).use { image -> Bitmap.makeFromImage(image).use(sample) }
            }
        } finally {
            close()
        }
    }

    @Test
    fun frostedMenuTriggerShadowSettlesWithoutFlashing() {
        val expanded = mutableStateOf(false)
        val scene = ImageComposeScene(width = 340, height = 334, density = Density(1f)) {
            LiquidTheme(isDark = false, renderQuality = LiquidRenderQuality.Frosted) {
                LiquidBackdropBox(
                    Modifier.fillMaxSize(),
                    background = { Box(Modifier.fillMaxSize().background(Color(0xFF87C6FA))) }
                ) {
                    Box(Modifier.padding(start = 40.dp, top = 250.dp)) {
                        LiquidMenu(
                            expanded = expanded.value, onExpandedChange = { expanded.value = it },
                            morphFromTrigger = false,
                            items = listOf(LiquidMenuItem("Name", onClick = {}))
                        ) { Text("Sort: Date Modified") }
                    }
                }
            }
        }
        val tail = scene.sampleRelease(Offset(122f, 272f), holdFrames = 8) { bitmap ->
            // Sample just below the 45 dp button, away from the popup and text.
            (90..130).map { (bitmap.getColor(it, 295) ushr 8) and 255 }.average()
        }.takeLast(24)
        assertTrue(expanded.value && tail.max() < 197 && tail.max() - tail.min() < 6, "Shadow: $tail")
    }

    @Test
    fun popoverLeavesNoButtonBehindDuringOpeningDip() {
        val expanded = mutableStateOf(false)
        val accent = Color(0xFF0A84FF)
        val scene = ImageComposeScene(width = 365, height = 280, density = Density(1f)) {
            LiquidTheme(isDark = false, renderQuality = LiquidRenderQuality.Liquid) {
                LiquidBackdropBox(
                    modifier = Modifier.fillMaxSize(),
                    background = { Box(Modifier.fillMaxSize().background(Color(0xFF99AAFA))) }
                ) { backdrop ->
                    Box(Modifier.padding(start = 42.dp, top = 36.dp)) {
                        LiquidPopover(
                            expanded = expanded.value, onDismissRequest = { expanded.value = false },
                            morphFromTrigger = true, triggerSurfaceColor = accent, backdrop = backdrop,
                            minWidth = 250.dp, maxWidth = 250.dp,
                            trigger = {
                                LiquidButton(
                                    modifier = Modifier.width(142.dp), style = LiquidButtonStyle.GlassProminent,
                                    tint = accent, onClick = { expanded.value = true }
                                ) { Text("Open Popover") }
                            }
                        ) { Box(Modifier.size(180.dp, 150.dp)) }
                    }
                }
            }
        }
        val red = scene.sampleRelease(Offset(110f, 57f), holdFrames = 8) { bitmap ->
            // The opening dip uncovers the trigger's top edge. Only the backdrop
            // (red = 153) should be visible there until the panel settles back.
            (90..130).map { (bitmap.getColor(it, 41) ushr 16) and 255 }.average()
        }
        assertTrue(expanded.value && red.first() < 120 && red.slice(5..9).min() > 135, "Trigger: $red")
    }

    @Test
    fun plainMenuDoesNotFlashBlackWhenOpeningInSolidMode() {
        val expanded = mutableStateOf(false)
        val scene = ImageComposeScene(width = 320, height = 220, density = Density(1f)) {
            LiquidTheme(isDark = false, renderQuality = LiquidRenderQuality.Solid) {
                Box(Modifier.fillMaxSize().background(Color(0xFF99AAFF)).padding(24.dp)) {
                    LiquidMenu(
                        expanded = expanded.value, onExpandedChange = { expanded.value = it },
                        triggerStyle = LiquidButtonStyle.Plain,
                        items = listOf(LiquidMenuItem("Notifications"), LiquidMenuItem("Resolution"))
                    ) { Text("Text Popover") }
                }
            }
        }
        val blue = scene.sampleRelease(Offset(80f, 46f), holdFrames = 4) { bitmap ->
            // Both the background and light menu are bright blue here, above the label.
            (66..94).map { bitmap.getColor(it, 35) and 255 }.average()
        }
        assertTrue(expanded.value && blue.min() > 180, "Menu fill: $blue")
    }

    @Test
    fun segmentedLabelStaysOnBaselineAsReleaseSpringCrossesRest() {
        val scene = ImageComposeScene(width = 280, height = 80, density = Density(1f)) {
            LiquidTheme(isDark = false, renderQuality = LiquidRenderQuality.Frosted) {
                Box(Modifier.padding(20.dp)) {
                    LiquidSegmentedControl(
                        listOf("Frosted Glass", "Solid (100%)"), 0, {},
                        modifier = Modifier.width(240.dp), solidSurface = true
                    )
                }
            }
        }
        val centers = scene.sampleRelease(Offset(80f, 43f), holdFrames = 40) { bitmap ->
            // Track the vertical centroid of the ink independently of horizontal scaling.
            var ink = 0
            var moment = 0
            for (y in 32..54) for (x in 32..128) {
                val weight = (190 - ((bitmap.getColor(x, y) ushr 8) and 255)).coerceAtLeast(0)
                ink += weight
                moment += y * weight
            }
            moment.toDouble() / ink
        }
        assertTrue(centers.zipWithNext().all { (a, b) -> abs(a - b) < 0.15 }, "Label centers: $centers")
    }

    @Test
    fun thickerFrostedMaterialsMaskMoreBackgroundInBothThemes() {
        for (dark in listOf(false, true)) {
            val scene = ImageComposeScene(width = 240, height = 80, density = Density(1f)) {
                LiquidTheme(isDark = dark, renderQuality = LiquidRenderQuality.Frosted) {
                    LiquidBackdropBox(
                        modifier = Modifier.fillMaxSize(),
                        background = { Box(Modifier.fillMaxSize().background(Color(0xFF507CC8))) }
                    ) {
                        Row {
                            for (style in listOf(
                                LiquidGlassDefaults.clear(isDark = dark),
                                LiquidGlassDefaults.regular(isDark = dark),
                                LiquidGlassDefaults.frosted(isDark = dark)
                            )) {
                                LiquidGlassSurface(Modifier.size(80.dp), style = style, shape = RectangleShape) {}
                            }
                        }
                    }
                }
            }
            try {
                scene.render(0L).close()
                scene.render(16_000_000L).use { image ->
                    Bitmap.makeFromImage(image).use { bitmap ->
                        val colors = listOf(40, 120, 200).map { bitmap.getColor(it, 40) }
                        val chroma = colors.map { (it and 255) - ((it ushr 16) and 255) }
                        assertTrue(chroma[0] > chroma[1] && chroma[1] > chroma[2] && chroma[2] > 20,
                            "Expected three distinct translucent materials, dark=$dark: $chroma")
                    }
                }
            } finally {
                scene.close()
            }
        }
    }

    @Test
    fun darkFrostedPopoverDoesNotFlashWhiteDuringEitherHandoff() {
        val accent = Color(0xFF28A8DD)
        var dismiss: (() -> Unit)? = null
        val open = mutableStateOf(false)
        val scene = ImageComposeScene(width = 320, height = 220, density = Density(1f)) {
            LiquidTheme(isDark = true, renderQuality = LiquidRenderQuality.Frosted) {
                SurfaceHost {
                    val host = useSurface()
                    val anchor = rememberLiquidPopoverAnchor()
                    LiquidBackdropBox(
                        modifier = Modifier.fillMaxSize(),
                        background = { Box(Modifier.fillMaxSize().background(Color(0xFF204C80))) }
                    ) { backdrop ->
                        Box(Modifier.padding(16.dp).size(96.dp, 44.dp).liquidPopoverAnchor(anchor).background(accent))
                        LaunchedEffect(open.value) {
                            if (open.value) host.showLiquidPopover<Unit>(
                                anchor = anchor, backdrop = backdrop, triggerSurfaceColor = accent
                            ) { close ->
                                dismiss = { close(Unit) }
                                Box(Modifier.size(180.dp, 90.dp))
                            }
                        }
                    }
                }
            }
        }
        var frame = 0L
        fun sample(): Int = scene.render(frame++ * 16_000_000L).use { image ->
            Bitmap.makeFromImage(image).use { bitmap ->
                // A blue trigger and dark blue backdrop both have little red. A white film
                // raises the entire interior's red channel, even during a moving handoff.
                var peak = 0
                for (y in 4 until bitmap.height step 5) for (x in 4 until bitmap.width step 5) {
                    peak = maxOf(peak, (bitmap.getColor(x, y) ushr 16) and 255)
                }
                peak
            }
        }
        try {
            val trigger = sample()
            open.value = true
            val opening = List(36) { sample() }
            checkNotNull(dismiss).invoke()
            val closing = List(36) { sample() }
            assertTrue(opening.max() < 100 && closing.max() < 100, "Red peaks: $opening / $closing")
            assertTrue(opening.last() != trigger && closing.last() == trigger, "Missing popover or trigger")
        } finally {
            scene.close()
        }
    }

    @Test
    fun frostBlursTheMovingBackdropButNotTheForegroundAndSolidIgnoresIt() {
        val tier = mutableStateOf(LiquidRenderQuality.Frosted)
        val flipped = mutableStateOf(false)
        val scene = ImageComposeScene(width = 240, height = 100, density = Density(1f)) {
            LiquidTheme(isDark = false, renderQuality = tier.value) {
                LiquidBackdropBox(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                    background = {
                        Row {
                            Box(Modifier.size(120.dp, 100.dp).background(if (flipped.value) Color.Blue else Color.Red))
                            Box(Modifier.size(120.dp, 100.dp).background(if (flipped.value) Color.Red else Color.Blue))
                        }
                    }
                ) {
                    LiquidGlassSurface(modifier = Modifier.size(160.dp, 60.dp), shape = RectangleShape) {
                        Box(Modifier.size(2.dp, 12.dp).background(Color.Black))
                    }
                }
            }
        }
        var time = 0L
        fun sample(): List<Int> {
            repeat(2) { scene.render(time).close(); time += 16_000_000L }
            return scene.render(time).use { image ->
                time += 16_000_000L
                Bitmap.makeFromImage(image).use { bitmap ->
                    listOf(bitmap.getColor(70, 36), bitmap.getColor(119, 36), bitmap.getColor(170, 36),
                        bitmap.getColor(119, 50), bitmap.getColor(118, 50))
                }
            }
        }
        fun redMinusBlue(c: Int) = ((c ushr 16) and 255) - (c and 255)
        try {
            val frost = sample()
            assertTrue(redMinusBlue(frost[0]) > 50 && redMinusBlue(frost[2]) < -50, "Missing background color: $frost")
            assertTrue(kotlin.math.abs(redMinusBlue(frost[1])) < 30, "Sharp background edge: $frost")
            assertTrue(frost[3] == 0xFF000000.toInt() && (frost[4] and 255) > 100, "Blurred foreground")
            flipped.value = true
            assertTrue(redMinusBlue(sample()[0]) < -50, "Stale background")
            tier.value = LiquidRenderQuality.Solid
            val solid = sample()
            flipped.value = false
            assertTrue(solid == sample() && solid[0] == solid[2], "Solid leaked background color")
            tier.value = LiquidRenderQuality.Frosted
            assertTrue(frost == sample(), "Frost did not recover after switching tiers")
        } finally {
            scene.close()
        }
    }

    @Test
    fun gaugeSpringOvershootRendersTheSameAsTheSettledEndpoint() {
        val value = mutableStateOf(0f)
        val scene = ImageComposeScene(width = 136, height = 68, density = Density(1f)) {
            MaterialTheme {
                LiquidTheme(isDark = false) {
                    Row {
                        LiquidGauge(value.value, style = LiquidGaugeStyle.AccessoryCircular, inGlassPlatter = false)
                        LiquidGauge(value.value, style = LiquidGaugeStyle.AccessoryCircularCapacity, inGlassPlatter = false)
                    }
                }
            }
        }
        try {
            fun frame(ms: Long) = scene.render(ms * 1_000_000L).use { image ->
                Bitmap.makeFromImage(image).use { bitmap ->
                    IntArray(bitmap.width * bitmap.height) { bitmap.getColor(it % bitmap.width, it / bitmap.width) }
                }
            }
            val empty = frame(0)
            value.value = 1f
            frame(16)
            frame(32)
            // The first rebound peaks about 325 ms after each full-range jump.
            val overshoot = frame(352)
            val full = frame(1000)
            assertTrue(!empty.contentEquals(full), "Gauge did not update")
            assertTrue(overshoot.contentEquals(full), "Gauge exceeded 100%")
            value.value = 0f
            frame(1016)
            frame(1032)
            assertTrue(frame(1352).contentEquals(empty), "Gauge dropped below 0%")
        } finally {
            scene.close()
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun draggingTabColorsOnlyTheCoveredPartsAtEveryQuality() {
        for (quality in LiquidRenderQuality.entries) {
            var selected = 0
            val scene = ImageComposeScene(width = 208, height = 84, density = Density(1f)) {
                LiquidTheme(isDark = false, renderQuality = quality) {
                    LiquidTabBar(
                        items = listOf("Left", "Right"),
                        selectedTabIndex = { selected },
                        onTabSelected = { index, _ -> selected = index },
                        colors = LiquidTabBarDefaults.colors(
                            activeItemColor = Color.Green,
                            inactiveItemColor = Color.Red
                        ),
                        inactiveItem = { _, _ ->
                            Box(Modifier.size(80.dp, 16.dp).background(LocalContentColor.current))
                        }
                    )
                }
            }
            try {
                scene.render(0L).close()
                fun touch(type: PointerEventType, x: Float) {
                    val pointer = ComposeScenePointer(PointerId(1L), Offset(x, 42f), pressed = true, type = PointerType.Touch)
                    scene.sendPointerEvent(type, listOf(pointer), buttons = PointerButtons(isPrimaryPressed = true))
                }
                touch(PointerEventType.Press, 54f)
                scene.render(16_000_000L).close()
                touch(PointerEventType.Move, 104f)
                for (i in 2..39) scene.render(i * 16_000_000L).close()
                assertTrue(selected == 0, "Selection changed before release")
                scene.render(640_000_000L).use { image ->
                    Bitmap.makeFromImage(image).use { bitmap ->
                        // The droplet straddles both tabs. Each bar should now have two colors.
                        for (x in listOf(28, 80, 128, 180)) {
                            val pixel = bitmap.getColor(x, 42)
                            val red = (pixel ushr 16) and 255
                            val green = (pixel ushr 8) and 255
                            val covered = x == 80 || x == 128
                            assertTrue(if (covered) green > red else red > green,
                                "$quality at x=$x: expected covered=$covered, got ${pixel.toUInt().toString(16)}")
                        }
                    }
                }
            } finally {
                scene.close()
            }
        }
    }

    @Test
    fun foundationPrimitivesRenderCleanlyWithAndWithoutReduceTransparency() {
        listOf(false, true).forEach { reduceTransparency ->
            val scene = ImageComposeScene(width = 640, height = 360, density = Density(1f)) {
                MaterialTheme {
                    LiquidTheme(
                        isDark = true,
                        accessibility = LiquidAccessibility(
                            reduceTransparency = reduceTransparency,
                            increaseContrast = reduceTransparency
                        )
                    ) {
                        LiquidBackdropBox(
                            modifier = Modifier.fillMaxSize(),
                            background = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.linearGradient(
                                                listOf(Color(0xFF0F172A), Color(0xFF2563EB), Color(0xFFEC4899))
                                            )
                                        )
                                )
                            }
                        ) { _ ->
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .liquidScrollEdgeEffect(style = LiquidScrollEdgeStyle.Soft)
                                    .padding(24.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    LiquidGlassSurface(
                                        modifier = Modifier.size(140.dp, 64.dp),
                                        style = LiquidGlassDefaults.regular(isDark = true)
                                    ) { Text("Regular") }
                                    LiquidGlassSurface(
                                        modifier = Modifier.size(140.dp, 64.dp),
                                        style = LiquidGlassDefaults.clear(isDark = true)
                                    ) { Text("Clear") }
                                    LiquidGlassSurface(
                                        modifier = Modifier.size(140.dp, 64.dp),
                                        shape = ConcentricRoundedShape(28.dp, 8.dp),
                                        style = LiquidGlassDefaults.prominent(isDark = true)
                                    ) { Text("Prominent") }
                                }
                                LiquidGlassSurface(
                                    modifier = Modifier.size(160.dp, 48.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    style = LiquidGlassDefaults.identity()
                                ) { Text("Identity") }
                            }
                        }
                    }
                }
            }
            try {
                val image = scene.render(0L)
                val bitmap = Bitmap.makeFromImage(image)
                assertTrue(bitmap.width == 640 && bitmap.height == 360)
                val centerPixel = bitmap.getColor(320, 60)
                assertTrue((centerPixel ushr 24) > 0, "Expected non-transparent rendered frame")
            } finally {
                scene.close()
            }
        }
    }

    @Test
    fun phase1ControlsAndMetaballButtonFusionRenderCleanly() {
        val quality = mutableStateOf(LiquidRenderQuality.Liquid)
        val scene = ImageComposeScene(width = 720, height = 480, density = Density(1f)) {
            MaterialTheme {
                LiquidTheme(isDark = false, renderQuality = quality.value) {
                    LiquidBackdropBox(
                        modifier = Modifier.fillMaxSize(),
                        background = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFFE0F2FE), Color(0xFFC7D2FE), Color(0xFFFBCFE8))
                                        )
                                    )
                            )
                        }
                    ) { backdrop ->
                        val groupState = rememberLiquidMetaballGroupState(spacing = 24.dp)
                        Column(
                            modifier = Modifier.fillMaxSize().padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                LiquidButton(onClick = {}, style = LiquidButtonStyle.Glass) { Text("Glass") }
                                LiquidButton(onClick = {}, style = LiquidButtonStyle.GlassProminent) { Text("Prominent") }
                                LiquidButton(onClick = {}, style = LiquidButtonStyle.Clear, size = LiquidButtonSize.Small) { Text("Clear") }
                                LiquidButton(onClick = {}, style = LiquidButtonStyle.Tinted) { Text("Tinted") }
                                LiquidButton(onClick = {}, style = LiquidButtonStyle.Plain) { Text("Plain") }
                                LiquidIconButton(onClick = {}) { Text("+") }
                            }

                            LiquidMetaballContainer(
                                state = groupState,
                                backdrop = backdrop,
                                modifier = Modifier.padding(4.dp)
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    LiquidButton(
                                        onClick = {},
                                        modifier = Modifier.liquidMetaball(state = groupState, key = "b1", unionId = "btns")
                                    ) { Text("Fuse A") }
                                    LiquidIconButton(
                                        onClick = {},
                                        modifier = Modifier.liquidMetaball(state = groupState, key = "b2", unionId = "btns")
                                    ) { Text("★") }
                                }
                            }

                            LiquidControlGroup {
                                Item(onClick = {}) { Text("Copy") }
                                Divider()
                                Item(onClick = {}) { Text("Share") }
                                Divider()
                                Item(onClick = {}) { Text("More") }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                LiquidToggle(checked = true, onCheckedChange = {})
                                LiquidToggle(checked = false, onCheckedChange = {})
                                LiquidStepper(value = 3, onValueChange = {}, valueRange = 0..10)
                            }

                            LiquidSlider(
                                value = 0.6f,
                                onValueChange = {},
                                steps = 4,
                                modifier = Modifier.width(300.dp)
                            )

                            LiquidSegmentedControl(
                                items = listOf("Day", "Week", "Month"),
                                selectedIndex = 1,
                                onSelectedIndexChange = {},
                                modifier = Modifier.width(320.dp)
                            )
                        }
                    }
                }
            }
        }
        try {
            val image = scene.render(0L)
            val bitmap = Bitmap.makeFromImage(image)
            assertTrue(bitmap.width == 720 && bitmap.height == 480)
            val centerPixel = bitmap.getColor(360, 240)
            assertTrue((centerPixel ushr 24) > 0, "Expected non-transparent rendered frame")
            var frame = 0L
            for (tier in LiquidRenderQuality.entries.reversed()) {
                quality.value = tier
                repeat(3) { scene.render(++frame * 16_000_000L).close() }
            }
        } finally {
            scene.close()
        }
    }

    @Test
    fun segmentedControlSelectedLabelRemainsHighContrastInLightMode() {
        val scene = ImageComposeScene(width = 360, height = 80, density = Density(1f)) {
            MaterialTheme {
                LiquidTheme(isDark = false) {
                    LiquidBackdropBox(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                        background = {
                            Box(Modifier.fillMaxSize().background(Color(0xFFE2E8F0)))
                        }
                    ) { _ ->
                        LiquidSegmentedControl(
                            items = listOf("ALPHA", "SELECTED", "OMEGA"),
                            selectedIndex = 1,
                            onSelectedIndexChange = {},
                            modifier = Modifier.width(300.dp)
                        )
                    }
                }
            }
        }
        try {
            val image = scene.render(0L)
            val bitmap = Bitmap.makeFromImage(image)
            // Scan the center band of the middle (selected) segment and verify dark text pixels exist
            var darkestLuma = 255
            for (y in 26..54) {
                for (x in 135..225) {
                    val c = bitmap.getColor(x, y)
                    val r = (c ushr 16) and 0xFF
                    val g = (c ushr 8) and 0xFF
                    val b = c and 0xFF
                    val luma = (r * 2126 + g * 7152 + b * 722) / 10000
                    if (luma < darkestLuma) darkestLuma = luma
                }
            }
            assertTrue(
                darkestLuma < 120,
                "Expected crisp dark text pixels inside light-mode selected segment, but darkestLuma=$darkestLuma"
            )
        } finally {
            scene.close()
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun pressedThumbsShowTrackColorWithBothGlassMaterials() {
        for (quality in listOf(LiquidRenderQuality.Liquid, LiquidRenderQuality.Frosted)) {
            checkPressedThumbs(quality)
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    private fun checkPressedThumbs(quality: LiquidRenderQuality) {
        val density = 2f
        val measuredToggleCenter = arrayOf<Offset?>(null)
        val measuredSliderCenter = arrayOf<Offset?>(null)
        val scene = ImageComposeScene(
            width = (640 * density).toInt(),
            height = (200 * density).toInt(),
            density = Density(density)
        ) {
            MaterialTheme {
                LiquidTheme(isDark = true, renderQuality = quality) {
                    LiquidBackdropBox(
                        modifier = Modifier.fillMaxSize(),
                        background = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFFFF6B6B), Color(0xFFFF9F43), Color(0xFF48DBFB))
                                        )
                                    )
                            )
                        }
                    ) { _ ->
                        Row(
                            modifier = Modifier.fillMaxSize().padding(32.dp),
                            horizontalArrangement = Arrangement.spacedBy(48.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LiquidToggle(
                                checked = true,
                                onCheckedChange = {},
                                modifier = Modifier.onGloballyPositioned { coords ->
                                    val b = coords.boundsInRoot()
                                    measuredToggleCenter[0] = Offset(b.right - 22f * density, b.center.y)
                                }
                            )
                            LiquidSlider(
                                value = 0.48f,
                                onValueChange = {},
                                modifier = Modifier
                                    .width(300.dp)
                                    .onGloballyPositioned { coords ->
                                        val b = coords.boundsInRoot()
                                        val thumbW = 38f * density
                                        val span = (b.width - thumbW).coerceAtLeast(1f)
                                        measuredSliderCenter[0] = Offset(b.left + thumbW / 2f + 0.48f * span, b.center.y)
                                    }
                            )
                        }
                    }
                }
            }
        }
        try {
            scene.render(0L).close()
            val togglePos = measuredToggleCenter[0] ?: error("Toggle bounds not measured")
            val sliderPos = measuredSliderCenter[0] ?: error("Slider bounds not measured")

            scene.sendPointerEvent(
                eventType = PointerEventType.Press,
                pointers = listOf(
                    ComposeScenePointer(id = PointerId(1L), position = togglePos, pressed = true, type = PointerType.Touch),
                    ComposeScenePointer(id = PointerId(2L), position = sliderPos, pressed = true, type = PointerType.Touch)
                ),
                buttons = PointerButtons(isPrimaryPressed = true)
            )
            for (i in 1..28) {
                scene.render(i * 16_000_000L).close()
            }
            val image = scene.render(30 * 16_000_000L)
            val bitmap = Bitmap.makeFromImage(image)
            image.close()

            val togglePixel = bitmap.getColor(togglePos.x.toInt(), togglePos.y.toInt())
            val tR = (togglePixel ushr 16) and 0xFF
            val tG = (togglePixel ushr 8) and 0xFF
            val tB = togglePixel and 0xFF
            assertTrue(
                !(tR > 235 && tG > 235 && tB > 235),
                "Expected $quality Toggle to show the green track, not opaque white ($tR,$tG,$tB)"
            )

            val sliderPixel = bitmap.getColor(sliderPos.x.toInt(), sliderPos.y.toInt())
            bitmap.close()
            val sR = (sliderPixel ushr 16) and 0xFF
            val sG = (sliderPixel ushr 8) and 0xFF
            val sB = sliderPixel and 0xFF
            assertTrue(
                !(sR > 235 && sG > 235 && sB > 235),
                "Expected $quality Slider to show the track, not opaque white ($sR,$sG,$sB)"
            )
        } finally {
            scene.close()
        }
    }

    @Test
    fun darkModeReduceTransparencyMaintainsLegibleDarkSurface() {
        val scene = ImageComposeScene(width = 320, height = 140, density = Density(1f)) {
            MaterialTheme {
                LiquidTheme(
                    isDark = true,
                    accessibility = LiquidAccessibility(reduceTransparency = true)
                ) {
                    LiquidBackdropBox(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                        background = {
                            Box(Modifier.fillMaxSize().background(Color(0xFF1E3A8A)))
                        }
                    ) { _ ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            LiquidGlassSurface(
                                modifier = Modifier.size(120.dp, 64.dp),
                                shape = RoundedCornerShape(20.dp),
                                style = LiquidGlassDefaults.regular(isDark = true)
                            ) { Text("Regular") }
                            LiquidGlassSurface(
                                modifier = Modifier.size(120.dp, 64.dp),
                                shape = RoundedCornerShape(20.dp),
                                style = LiquidGlassDefaults.clear(isDark = true)
                            ) { Text("Clear") }
                        }
                    }
                }
            }
        }
        try {
            val bitmap = Bitmap.makeFromImage(scene.render(0L))
            // Sample corners of both Regular and Clear surfaces (away from centered text)
            for ((label, pt) in listOf("Regular" to (48 to 48), "Clear" to (180 to 48))) {
                val c = bitmap.getColor(pt.first, pt.second)
                val r = (c ushr 16) and 0xFF
                val g = (c ushr 8) and 0xFF
                val b = c and 0xFF
                val luma = (r * 2126 + g * 7152 + b * 722) / 10000
                assertTrue(
                    luma < 90,
                    "Expected dark solid fallback for dark-mode $label with ReduceTransparency, got luma=$luma ($r,$g,$b)"
                )
            }
        } finally {
            scene.close()
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun liquidToggleDragDecidesStateByReleasePosition() {
        val density = 2f
        val checkedState = mutableStateOf(false)
        var toggleBounds = androidx.compose.ui.geometry.Rect.Zero
        val scene = ImageComposeScene(
            width = (240 * density).toInt(),
            height = (120 * density).toInt(),
            density = Density(density)
        ) {
            MaterialTheme {
                LiquidTheme(isDark = false) {
                    LiquidBackdropBox(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                        background = { Box(Modifier.fillMaxSize().background(Color(0xFFF2F2F7))) }
                    ) { _ ->
                        LiquidToggle(
                            checked = checkedState.value,
                            onCheckedChange = { checkedState.value = it },
                            modifier = Modifier.onGloballyPositioned { toggleBounds = it.boundsInRoot() }
                        )
                    }
                }
            }
        }
        try {
            scene.render(0L)
            val startLeft = Offset(toggleBounds.left + 16f * density, toggleBounds.center.y)
            val spanPx = 22f * density

            // 1. OFF -> drag only 25% right (past threshold, < 50%) -> release -> stays OFF
            scene.sendPointerEvent(
                eventType = PointerEventType.Press,
                pointers = listOf(ComposeScenePointer(PointerId(1L), startLeft, pressed = true, type = PointerType.Touch)),
                buttons = PointerButtons(isPrimaryPressed = true)
            )
            scene.render(16_000_000L)
            val quarterRight = Offset(startLeft.x + spanPx * 0.25f, startLeft.y)
            scene.sendPointerEvent(
                eventType = PointerEventType.Move,
                pointers = listOf(ComposeScenePointer(PointerId(1L), quarterRight, pressed = true, type = PointerType.Touch)),
                buttons = PointerButtons(isPrimaryPressed = true)
            )
            scene.render(32_000_000L)
            scene.sendPointerEvent(
                eventType = PointerEventType.Release,
                pointers = listOf(ComposeScenePointer(PointerId(1L), quarterRight, pressed = false, type = PointerType.Touch)),
                buttons = PointerButtons(isPrimaryPressed = false)
            )
            scene.render(48_000_000L)
            assertTrue(!checkedState.value, "Expected toggle to remain OFF when released at 25% drag")

            // 2. OFF -> drag 85% right (> 50%) -> release -> turns ON
            scene.sendPointerEvent(
                eventType = PointerEventType.Press,
                pointers = listOf(ComposeScenePointer(PointerId(2L), startLeft, pressed = true, type = PointerType.Touch)),
                buttons = PointerButtons(isPrimaryPressed = true)
            )
            scene.render(64_000_000L)
            val pastHalf = Offset(startLeft.x + spanPx * 0.85f, startLeft.y)
            scene.sendPointerEvent(
                eventType = PointerEventType.Move,
                pointers = listOf(ComposeScenePointer(PointerId(2L), pastHalf, pressed = true, type = PointerType.Touch)),
                buttons = PointerButtons(isPrimaryPressed = true)
            )
            scene.render(80_000_000L)
            scene.sendPointerEvent(
                eventType = PointerEventType.Release,
                pointers = listOf(ComposeScenePointer(PointerId(2L), pastHalf, pressed = false, type = PointerType.Touch)),
                buttons = PointerButtons(isPrimaryPressed = false)
            )
            scene.render(96_000_000L)
            assertTrue(checkedState.value, "Expected toggle to switch ON when released at 85% drag")

            // Let settle to 1.0f
            for (i in 7..25) scene.render(i * 16_000_000L)

            // 3. ON -> drag 80% left (to ~20%) -> release -> turns OFF
            val startRight = Offset(toggleBounds.right - 16f * density, toggleBounds.center.y)
            scene.sendPointerEvent(
                eventType = PointerEventType.Press,
                pointers = listOf(ComposeScenePointer(PointerId(3L), startRight, pressed = true, type = PointerType.Touch)),
                buttons = PointerButtons(isPrimaryPressed = true)
            )
            scene.render(26 * 16_000_000L)
            val backLeft = Offset(startRight.x - spanPx * 0.80f, startRight.y)
            scene.sendPointerEvent(
                eventType = PointerEventType.Move,
                pointers = listOf(ComposeScenePointer(PointerId(3L), backLeft, pressed = true, type = PointerType.Touch)),
                buttons = PointerButtons(isPrimaryPressed = true)
            )
            scene.render(27 * 16_000_000L)
            scene.sendPointerEvent(
                eventType = PointerEventType.Release,
                pointers = listOf(ComposeScenePointer(PointerId(3L), backLeft, pressed = false, type = PointerType.Touch)),
                buttons = PointerButtons(isPrimaryPressed = false)
            )
            scene.render(28 * 16_000_000L)
            assertTrue(!checkedState.value, "Expected toggle to switch OFF when dragged back to 20% and released")
        } finally {
            scene.close()
        }
    }

    @Test
    fun phase2SwiftUiComponentsAndButtonRolesRenderCleanly() {
        val scene = ImageComposeScene(width = 720, height = 520, density = Density(1f)) {
            MaterialTheme {
                LiquidTheme(isDark = true) {
                    LiquidBackdropBox(
                        modifier = Modifier.fillMaxSize(),
                        background = {
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .background(Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF1D4ED8), Color(0xFF7C3AED))))
                            )
                        }
                    ) { _ ->
                        Column(
                            modifier = Modifier.fillMaxSize().padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                LiquidButton(onClick = {}, role = LiquidButtonRole.Confirm, tint = Color(0xFFFFE600)) { Text("Confirm") }
                                LiquidButton(onClick = {}, style = LiquidButtonStyle.Glass, role = LiquidButtonRole.Destructive) { Text("Delete") }
                                LiquidButton(onClick = {}, role = LiquidButtonRole.Cancel) { Text("Cancel") }
                                LiquidButton(onClick = {}, style = LiquidButtonStyle.Glass, tint = Color(0xFFBF5AF2)) { Text("RGB Glass") }
                            }
                            LiquidSearchBar(query = "Liquid", onQueryChange = {}, modifier = Modifier.width(360.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                LiquidProgressView(progress = 0.65f, tint = Color(0xFF30D158), inGlassPlatter = true, modifier = Modifier.width(180.dp))
                                LiquidProgressView(progress = 0.75f, style = LiquidProgressStyle.Circular, inGlassPlatter = true)
                                LiquidProgressView(progress = null, style = LiquidProgressStyle.Circular)
                                LiquidBadge(count = 128)
                                LiquidChip(selected = true, onClick = {}, tint = Color(0xFFFF375F)) { Text("Featured") }
                            }
                            LiquidMenu(
                                expanded = true,
                                onDismissRequest = {},
                                header = "ACTIONS",
                                items = listOf(
                                    LiquidMenuItem("Sort by Date", selected = true, onClick = {}),
                                    LiquidMenuItem("Remove", destructive = true, onClick = {})
                                )
                            )
                        }
                    }
                }
            }
        }
        try {
            val bitmap = Bitmap.makeFromImage(scene.render(0L))
            assertTrue(bitmap.width == 720 && bitmap.height == 520)
            assertTrue((bitmap.getColor(360, 260) ushr 24) > 0)
        } finally {
            scene.close()
        }
    }

    @Test
    fun extendedSwiftUiComponentsRenderCleanly() {
        val scene = ImageComposeScene(width = 760, height = 640, density = Density(1f)) {
            LiquidTheme(isDark = true) {
                Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0A0F1E))) {
                    LiquidBackdropBox(
                        modifier = Modifier.fillMaxSize(),
                        background = {
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .background(Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF1D4ED8), Color(0xFF7C3AED))))
                            )
                        }
                    ) { _ ->
                        Column(
                            modifier = Modifier.fillMaxSize().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LiquidNavigationBar(title = "Gallery", subtitle = "iOS 26")
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                LiquidTextField(value = "hello", onValueChange = {}, placeholder = "Email", modifier = Modifier.width(200.dp))
                                LiquidSecureField(value = "secret", onValueChange = {}, modifier = Modifier.width(200.dp))
                                LiquidGauge(value = 0.72f, style = LiquidGaugeStyle.AccessoryCircular)
                            }
                            LiquidFloatingToolbar(
                                items = listOf(
                                    LiquidToolbarItem("a", "Filter", onClick = {}),
                                    LiquidToolbarItem("b", "Share", prominent = true, badgeCount = 2, onClick = {})
                                )
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                LiquidList(
                                    header = "SETTINGS",
                                    rows = listOf(LiquidListRow("Appearance", valueText = "Dark", showChevron = true)),
                                    modifier = Modifier.width(240.dp)
                                )
                                LiquidDisclosureGroup(
                                    title = "Optics",
                                    expanded = true,
                                    onExpandedChange = {},
                                    modifier = Modifier.width(220.dp)
                                ) {
                                    Text("Enabled")
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                LiquidAlert(
                                    isPresented = true,
                                    onDismissRequest = {},
                                    title = "Confirm",
                                    message = "Continue?",
                                    actions = listOf(
                                        LiquidAlertAction("Cancel", role = LiquidButtonRole.Cancel) {},
                                        LiquidAlertAction("OK", role = LiquidButtonRole.Confirm) {}
                                    )
                                )
                                LiquidSheet(isPresented = true, onDismissRequest = {}, title = "Inspector", modifier = Modifier.width(220.dp)) {
                                    Text("Sheet content")
                                }
                                LiquidConfirmationDialog(
                                    isPresented = true,
                                    onDismissRequest = {},
                                    title = "Export",
                                    actions = listOf(LiquidAlertAction("PDF") {})
                                )
                            }
                        }
                    }
                }
            }
        }
        try {
            val bitmap = Bitmap.makeFromImage(scene.render(0L))
            assertTrue(bitmap.width == 760 && bitmap.height == 640)
            assertTrue((bitmap.getColor(380, 320) ushr 24) > 0)
        } finally {
            scene.close()
        }
    }
}
