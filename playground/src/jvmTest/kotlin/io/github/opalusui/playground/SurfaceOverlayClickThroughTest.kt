package io.github.opalusui.playground

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerButtons
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.scene.ComposeScenePointer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import io.github.opalusui.opalus.ui.liquid.controls.LiquidAlertAction
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButton
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButtonRole
import io.github.opalusui.opalus.ui.liquid.controls.LiquidMenuContent
import io.github.opalusui.opalus.ui.liquid.controls.LiquidMenuItem
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSheetDetent
import io.github.opalusui.opalus.ui.liquid.controls.showLiquidAlert
import io.github.opalusui.opalus.ui.liquid.controls.showLiquidConfirmationDialog
import io.github.opalusui.opalus.ui.liquid.controls.showLiquidPopover
import io.github.opalusui.opalus.ui.liquid.controls.showLiquidSheet
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.surface.SurfaceController
import io.github.opalusui.opalus.ui.surface.SurfaceHost
import io.github.opalusui.opalus.ui.surface.useSurface
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SurfaceOverlayClickThroughTest {

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    private fun verifyOverlayBlocksCardTapAndDismissesOnScrim(
        name: String,
        cardTap: Offset,
        launchOverlay: suspend SurfaceController.() -> Unit
    ) {
        var dismissed = false
        val scene = ImageComposeScene(360, 800, density = Density(1f)) {
            LiquidTheme(isDark = false) {
                Box(Modifier.fillMaxSize().background(Color.White)) {
                    SurfaceHost {
                        val surface = useSurface()
                        LaunchedEffect(Unit) {
                            surface.launchOverlay()
                            dismissed = true
                        }
                    }
                }
            }
        }
        var frame = 0L
        fun advance(count: Int) = repeat(count) { scene.render(frame++ * 16_000_000L).close() }
        fun tap(pos: Offset) {
            scene.sendPointerEvent(
                PointerEventType.Press,
                listOf(ComposeScenePointer(PointerId(1), pos, pressed = true, type = PointerType.Mouse)),
                buttons = PointerButtons(isPrimaryPressed = true),
                timeMillis = frame * 16
            )
            advance(2)
            scene.sendPointerEvent(
                PointerEventType.Release,
                listOf(ComposeScenePointer(PointerId(1), pos, pressed = false, type = PointerType.Mouse)),
                buttons = PointerButtons(isPrimaryPressed = false),
                timeMillis = frame * 16
            )
            advance(5)
        }
        fun settleWallClock() {
            Thread.sleep(420L)
            advance(25)
        }
        try {
            advance(30)
            assertFalse(dismissed, "$name should stay open initially")

            // Tapping non-button area inside the glass card must NOT dismiss the overlay.
            tap(cardTap)
            settleWallClock()
            assertFalse(dismissed, "$name dismissed when tapping non-button area at $cardTap")

            // Tapping outer scrim must dismiss the overlay.
            tap(Offset(12f, 12f))
            settleWallClock()
            assertTrue(dismissed, "$name did not dismiss when tapping outer scrim")
        } finally {
            scene.close()
        }
    }

    @Test
    fun alertBlocksCardTapAndDismissesOnScrim() {
        verifyOverlayBlocksCardTapAndDismissesOnScrim(
            name = "showLiquidAlert",
            cardTap = Offset(180f, 348f)
        ) {
            showLiquidAlert(
                title = "System Alert",
                message = "Tap inside this card should not dismiss it.",
                actions = listOf(
                    LiquidAlertAction("Cancel", LiquidButtonRole.Cancel) {},
                    LiquidAlertAction("OK", LiquidButtonRole.Confirm) {}
                )
            )
        }
    }

    @Test
    fun confirmationDialogBlocksCardTapAndDismissesOnScrim() {
        verifyOverlayBlocksCardTapAndDismissesOnScrim(
            name = "showLiquidConfirmationDialog",
            cardTap = Offset(180f, 526f)
        ) {
            showLiquidConfirmationDialog(
                title = "Confirmation",
                message = "Tap title or padding should not dismiss.",
                actions = listOf(
                    LiquidAlertAction("Option 1") {},
                    LiquidAlertAction("Option 2") {}
                )
            )
        }
    }

    @Test
    fun sheetBlocksCardTapAndDismissesOnScrim() {
        verifyOverlayBlocksCardTapAndDismissesOnScrim(
            name = "showLiquidSheet",
            cardTap = Offset(180f, 540f)
        ) {
            showLiquidSheet(
                title = "Sheet Title",
                detent = LiquidSheetDetent.Medium
            ) {
                Box(Modifier.fillMaxWidth().height(220.dp)) {
                    Text("Sheet Body")
                }
            }
        }
    }

    @Test
    fun popoverBlocksCardTapAndDismissesOnScrim() {
        verifyOverlayBlocksCardTapAndDismissesOnScrim(
            name = "showLiquidPopover",
            cardTap = Offset(180f, 360f)
        ) {
            showLiquidPopover<Unit> { dismiss ->
                Text("Popover Header")
                Spacer(Modifier.height(40.dp))
                LiquidButton(onClick = { dismiss(Unit) }) {
                    Text("Close")
                }
            }
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun menuItemHighlightsImmediatelyOnPressWithoutDrag() {
        val scene = ImageComposeScene(260, 180, density = Density(1f)) {
            LiquidTheme(isDark = false) {
                Box(Modifier.fillMaxSize().background(Color.White)) {
                    LiquidMenuContent(
                        items = listOf(
                            LiquidMenuItem("Option 1") {},
                            LiquidMenuItem("Option 2") {},
                            LiquidMenuItem("Option 3") {}
                        ),
                        onDismissRequest = {}
                    )
                }
            }
        }
        var frame = 0L
        fun advance(count: Int) = repeat(count) { scene.render(frame++ * 16_000_000L).close() }
        fun sampleRow1() = scene.render(frame++ * 16_000_000L).use { image ->
            org.jetbrains.skia.Bitmap.makeFromImage(image).use { bmp ->
                (20..240 step 10).map { x -> bmp.getColor(x, 24) }
            }
        }
        try {
            advance(6)
            val beforePress = sampleRow1()
            scene.sendPointerEvent(
                PointerEventType.Press,
                listOf(ComposeScenePointer(PointerId(1), Offset(120f, 24f), pressed = true, type = PointerType.Mouse)),
                buttons = PointerButtons(isPrimaryPressed = true),
                timeMillis = frame * 16
            )
            advance(8)
            val duringPress = sampleRow1()
            val changed = beforePress.indices.count { beforePress[it] != duringPress[it] }
            assertTrue(changed > 5, "Expected immediate press highlight without dragging, changed=$changed")
        } finally {
            scene.close()
        }
    }
}
