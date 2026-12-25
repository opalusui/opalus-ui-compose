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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import io.github.opalusui.opalus.ui.liquid.controls.LiquidProgressStyle
import io.github.opalusui.opalus.ui.liquid.controls.LiquidProgressView
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSearchBar
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSegmentedControl
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSlider
import io.github.opalusui.opalus.ui.liquid.controls.LiquidStepper
import io.github.opalusui.opalus.ui.liquid.controls.LiquidToggle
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
import org.jetbrains.skia.Bitmap
import kotlin.test.Test
import kotlin.test.assertTrue

class LiquidControlsRenderSmokeTest {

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
        val scene = ImageComposeScene(width = 720, height = 480, density = Density(1f)) {
            MaterialTheme {
                LiquidTheme(isDark = false) {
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
    fun activePressedToggleAndSliderRenderTranslucentRefractiveGlassDroplets() {
        val density = 2f
        val measuredToggleCenter = arrayOf<Offset?>(null)
        val measuredSliderCenter = arrayOf<Offset?>(null)
        val scene = ImageComposeScene(
            width = (640 * density).toInt(),
            height = (200 * density).toInt(),
            density = Density(density)
        ) {
            MaterialTheme {
                LiquidTheme(isDark = true) {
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
            scene.render(0L)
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
                scene.render(i * 16_000_000L)
            }
            val image = scene.render(30 * 16_000_000L)
            val bitmap = Bitmap.makeFromImage(image)

            val togglePixel = bitmap.getColor(togglePos.x.toInt(), togglePos.y.toInt())
            val tR = (togglePixel ushr 16) and 0xFF
            val tG = (togglePixel ushr 8) and 0xFF
            val tB = togglePixel and 0xFF
            assertTrue(
                !(tR > 235 && tG > 235 && tB > 235),
                "Expected active Toggle droplet to refract green track, not opaque white ($tR,$tG,$tB)"
            )

            val sliderPixel = bitmap.getColor(sliderPos.x.toInt(), sliderPos.y.toInt())
            val sR = (sliderPixel ushr 16) and 0xFF
            val sG = (sliderPixel ushr 8) and 0xFF
            val sB = sliderPixel and 0xFF
            assertTrue(
                !(sR > 235 && sG > 235 && sB > 235),
                "Expected active Slider droplet to refract track, not opaque white ($sR,$sG,$sB)"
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
                                    visible = true,
                                    onDismissRequest = {},
                                    title = "Confirm",
                                    message = "Continue?",
                                    actions = listOf(
                                        LiquidAlertAction("Cancel", role = LiquidButtonRole.Cancel) {},
                                        LiquidAlertAction("OK", role = LiquidButtonRole.Confirm) {}
                                    )
                                )
                                LiquidSheet(visible = true, onDismissRequest = {}, title = "Inspector", modifier = Modifier.width(220.dp)) {
                                    Text("Sheet content")
                                }
                                LiquidConfirmationDialog(
                                    visible = true,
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
