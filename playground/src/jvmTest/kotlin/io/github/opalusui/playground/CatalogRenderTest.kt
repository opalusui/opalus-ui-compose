package io.github.opalusui.playground

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import io.github.opalusui.opalus.ui.liquid.controls.LiquidStepper
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.scene.ComposeScenePointer
import kotlin.test.Test
import kotlin.test.assertTrue

class CatalogRenderTest {
    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test fun stepperGlyphsFollowDragAndSettle() {
        var value = 3
        val scene = ImageComposeScene(320, 120, density = Density(2f)) {
            LiquidTheme(isDark = false) {
                Box(Modifier.fillMaxSize().background(Color.White), contentAlignment = Alignment.Center) {
                    LiquidStepper(value, { value = it }, autoRepeat = false)
                }
            }
        }
        var frame = 0L
        fun advance() = repeat(14) { scene.render(frame++ * 16_000_000L).close() }
        fun pointer(type: PointerEventType, x: Float, y: Float) {
            val down = type != PointerEventType.Release
            scene.sendPointerEvent(type,
                listOf(ComposeScenePointer(PointerId(1), Offset(x, y), pressed = down, type = PointerType.Mouse)),
                buttons = PointerButtons(isPrimaryPressed = down), timeMillis = frame * 16)
            advance()
        }
        fun glyphs(name: String) = scene.render(frame++ * 16_000_000L).use { image ->
            image.encodeToData()!!.use { java.io.File("build/stepper-$name.png").writeBytes(it.bytes) }
            org.jetbrains.skia.Bitmap.makeFromImage(image).use { bitmap ->
                listOf(113, 207).map { center ->
                    (40..80).flatMap { y -> (center - 20..center + 20).mapNotNull { x ->
                        if ((bitmap.getColor(x, y) and 255) < 100) y * 320 + x else null
                    } }.toSet()
                }
            }
        }
        try {
            advance()
            val idle = glyphs("idle")
            pointer(PointerEventType.Press, 207f, 60f)
            val pressed = glyphs("pressed")
            pointer(PointerEventType.Move, 95f, 91f)
            val dragged = glyphs("drag")
            pointer(PointerEventType.Release, 95f, 91f)
            assertTrue(value == 3)
            repeat(4) { advance() }
            val settled = glyphs("settled")
            fun Set<Int>.centerX() = map { it % 320 }.average()
            fun Set<Int>.width() = maxOf { it % 320 } - minOf { it % 320 } + 1
            for (i in idle.indices) {
                assertTrue(idle[i].size > 50 && dragged[i].size.toDouble() / idle[i].size in 0.75..1.35)
                assertTrue(dragged[i].centerX() < pressed[i].centerX(), "Glyph did not follow the leftward pull")
                assertTrue(dragged[i].width() > idle[i].width(), "Glyph did not stretch")
                assertTrue(kotlin.math.abs(settled[i].centerX() - idle[i].centerX()) < 1.0)
            }
        } finally { scene.close() }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test fun navigateAndCustomize() {
        var back: (() -> Unit)? = null
        val scene = ImageComposeScene(360, 800, density = Density(1f)) {
            Playground(initialDark = false) { enabled, action -> back = action.takeIf { enabled } }
        }
        var frame = 0L
        fun advance(count: Int) = repeat(count) { scene.render(frame++ * 16_000_000L).close() }
        fun pointer(x: Float, y: Float, down: Boolean) {
                scene.sendPointerEvent(if (down) PointerEventType.Press else PointerEventType.Release,
                    listOf(ComposeScenePointer(PointerId(1), Offset(x, y), pressed = down, type = PointerType.Mouse)),
                    buttons = PointerButtons(isPrimaryPressed = down), timeMillis = frame * 16)
            advance(3)
        }
        fun click(x: Float, y: Float) {
            pointer(x, y, true)
            pointer(x, y, false)
        }
        fun capture(name: String, x: Int = 267, y: Int = 355) = scene.render(frame++ * 16_000_000L).use { image ->
            image.encodeToData()!!.use { java.io.File("build/$name.png").writeBytes(it.bytes) }
            org.jetbrains.skia.Bitmap.makeFromImage(image).use { it.getColor(x, y) }
        }
        try {
            advance(6)
            val blue = capture("start")
            val idle = capture("idle", 120, 465)
            pointer(100f, 465f, true)
            advance(6)
            val pressed = capture("pressed", 120, 465)
            pointer(100f, 465f, false)
            assertTrue(pressed != idle, "Expected visible press feedback")
            advance(28)
            click(120f, 120f)
            advance(28)
            checkNotNull(back).invoke()
            advance(5)
            capture("return")
            advance(24)
            checkNotNull(back).invoke()
            advance(28)
            assertTrue(back == null)
            click(274f, 165f)
            advance(45)
            capture("language")
            click(36f, 66f)
            advance(45)
            click(110f, 355f)
            advance(50)
            capture("palette")
            click(215f, 405f)
            advance(50)
            val purple = capture("selected")
            assertTrue(blue != purple && (purple shr 16 and 255) > (purple shr 8 and 255))
            click(100f, 110f)
            advance(30)
            click(110f, 355f)
            advance(50)
            capture("palette-dark")
        } finally {
            scene.close()
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test fun openOverlays() {
        val targets = listOf(Sample.Alert to 195f, Sample.Alert to 249f, Sample.Sheet to 195f, Sample.ConfirmationDialog to 195f,
            Sample.ContextMenu to 195f, Sample.Popover to 195f, Sample.Menu to 195f)
        for ((sample, y) in targets) for (dark in listOf(false, true)) {
            val panelRows = when (sample) {
                Sample.Sheet, Sample.ConfirmationDialog -> 600..770
                Sample.Alert -> 340..460
                else -> 230..340
            }
            val secondary = sample == Sample.ContextMenu
            val scene = ImageComposeScene(360, 800, density = Density(1f)) {
                Playground(sample, Language.ZH, initialDark = dark)
            }
            var frame = 0L
            fun capture(name: String) = scene.render(frame++ * 16_000_000L).use { image ->
                image.encodeToData()!!.use { val suffix = if (dark) "-dark" else ""
                    java.io.File("build/$name$suffix.png").writeBytes(it.bytes)
                }
                org.jetbrains.skia.Bitmap.makeFromImage(image).use { bitmap ->
                    (90..270 step 10).flatMap { x -> (panelRows step 10).map { y -> bitmap.getColor(x, y) } }
                }
            }
            try {
                fun advance(count: Int) = repeat(count) { scene.render(frame++ * 16_000_000L).close() }
                advance(5)
                val idle = capture("before-$sample")
                for (down in listOf(true, false)) {
                    scene.sendPointerEvent(if (down) PointerEventType.Press else PointerEventType.Release,
                        listOf(ComposeScenePointer(PointerId(1), Offset(180f, y), pressed = down, type = PointerType.Mouse)),
                        buttons = PointerButtons(isPrimaryPressed = down && !secondary, isSecondaryPressed = down && secondary), timeMillis = frame * 16)
                    advance(3)
                }
                advance(35)
                val shown = capture(if (y == 249f) "open-PhotoAccess" else "open-$sample")
                assertTrue(shown.indices.count { shown[it] != idle[it] } > 20, "$sample did not open (dark=$dark)")
            } finally {
                scene.close()
            }
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test fun openCoreDialogsAndDrawer() {
        val targets = listOf(
            Triple(Sample.Dialogs, 195f, "alert"),
            Triple(Sample.Dialogs, 249f, "confirm"),
            Triple(Sample.Drawers, 195f, "drawer")
        )
        for ((sample, y, label) in targets) for (dark in listOf(false, true)) {
            val panelRows = if (sample == Sample.Dialogs) 250..550 else 650..790
            val scene = ImageComposeScene(360, 800, density = Density(1f)) {
                Playground(sample, Language.ZH, initialDark = dark)
            }
            var frame = 0L
            fun capture(name: String) = scene.render(frame++ * 16_000_000L).use { image ->
                image.encodeToData()!!.use {
                    val suffix = if (dark) "-dark" else ""
                    java.io.File("build/$name$suffix.png").writeBytes(it.bytes)
                }
                org.jetbrains.skia.Bitmap.makeFromImage(image).use { bitmap ->
                    (90..270 step 10).flatMap { x -> (panelRows step 10).map { row -> bitmap.getColor(x, row) } }
                }
            }
            try {
                fun advance(count: Int) = repeat(count) { scene.render(frame++ * 16_000_000L).close() }
                advance(5)
                val idle = capture("before-core-$label")
                for (down in listOf(true, false)) {
                    scene.sendPointerEvent(
                        if (down) PointerEventType.Press else PointerEventType.Release,
                        listOf(ComposeScenePointer(PointerId(1), Offset(180f, y), pressed = down, type = PointerType.Mouse)),
                        buttons = PointerButtons(isPrimaryPressed = down),
                        timeMillis = frame * 16
                    )
                    advance(3)
                }
                advance(35)
                val shown = capture("open-core-$label")
                assertTrue(shown.indices.count { shown[it] != idle[it] } > 20, "Core $label did not open (dark=$dark)")
            } finally {
                scene.close()
            }
        }
    }

    @Test fun renderEveryPage() {
        for (compact in listOf(false, true)) {
            for (sample in listOf(null) + Sample.entries) {
                val scene = ImageComposeScene(if (compact) 360 else 1120, 800, density = Density(1f)) {
                    Playground(sample, if (compact) Language.EN else Language.ZH, initialDark = compact)
                }
                try {
                    repeat(3) { frame -> scene.render(frame * 16_000_000L).close() }
                    if (sample == null || sample in listOf(Sample.TabBar, Sample.Slider, Sample.Button, Sample.Popover, Sample.DatePicker, Sample.ColorPicker, Sample.Picker, Sample.List,
                            Sample.SegmentedControl, Sample.NavigationSplitView, Sample.Sidebar, Sample.NavigationBar, Sample.TabBarBottomAccessory)) {
                        scene.render(48_000_000L).use { image ->
                            image.encodeToData()!!.use { data ->
                                java.io.File("build/preview-$sample-$compact.png").writeBytes(data.bytes)
                            }
                        }
                    }
                } catch (error: Throwable) {
                    throw AssertionError("${sample?.api}, compact=$compact", error)
                } finally {
                    scene.close()
                }
            }
        }
    }
}
