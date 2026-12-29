package io.github.opalusui.playground

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerButtons
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.scene.ComposeScenePointer
import androidx.compose.ui.unit.Density
import org.jetbrains.skia.Bitmap
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PredictiveBackTest {
    private fun captureRegion(scene: ImageComposeScene, frame: Long, xRange: IntRange, yRange: IntRange): List<Int> =
        scene.render(frame * 16_000_000L).use { image ->
            Bitmap.makeFromImage(image).use { bitmap ->
                buildList {
                    for (y in yRange step 4) {
                        for (x in xRange step 4) {
                            add(bitmap.getColor(x, y))
                        }
                    }
                }
            }
        }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    private fun pointer(
        scene: ImageComposeScene,
        frame: Long,
        type: PointerEventType,
        x: Float,
        y: Float,
        down: Boolean
    ) {
        scene.sendPointerEvent(
            type,
            listOf(ComposeScenePointer(PointerId(1), Offset(x, y), pressed = down, type = PointerType.Mouse)),
            buttons = PointerButtons(isPrimaryPressed = down),
            timeMillis = frame * 16
        )
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun fullPageSwipeFromCenterRevealsPreviousPageAndCommits() {
        var backEnabled = false
        var invokeBack: (() -> Unit)? = null
        val scene = ImageComposeScene(360, 800, density = Density(1f)) {
            Playground(Sample.Button, Language.ZH, initialDark = false) { enabled, action ->
                backEnabled = enabled
                invokeBack = action
            }
        }
        var frame = 0L
        fun advance(count: Int) = repeat(count) { scene.render(frame++ * 16_000_000L).close() }
        try {
            advance(6)
            assertTrue(backEnabled)

            // Drag right from empty center area (not left edge!)
            pointer(scene, frame++, PointerEventType.Press, 160f, 450f, true)
            advance(2)
            pointer(scene, frame++, PointerEventType.Move, 195f, 450f, true)
            advance(2)
            pointer(scene, frame++, PointerEventType.Move, 310f, 450f, true)
            advance(4)

            val revealed = captureRegion(scene, frame++, 20..140, 120..500)
            val bg = 0xFFF5F5F7.toInt()
            val nonBgCount = revealed.count { it != bg }
            assertTrue(nonBgCount > 20, "Expected previous page content visible during center swipe, got $nonBgCount non-bg samples")

            pointer(scene, frame++, PointerEventType.Release, 310f, 450f, false)
            advance(30)

            // Should now be cleanly settled on category list (depth 1): one more back returns to root (depth 0).
            assertTrue(backEnabled)
            checkNotNull(invokeBack).invoke()
            advance(30)
            assertFalse(backEnabled, "Expected to reach root page after one additional back")
        } finally {
            scene.close()
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun diagonalMidSwipeDoesNotFreezeAndCancelsCleanly() {
        var backEnabled = false
        var invokeBack: (() -> Unit)? = null
        val scene = ImageComposeScene(360, 800, density = Density(1f)) {
            Playground(Sample.Button, Language.ZH, initialDark = false) { enabled, action ->
                backEnabled = enabled
                invokeBack = action
            }
        }
        var frame = 0L
        fun advance(count: Int) = repeat(count) { scene.render(frame++ * 16_000_000L).close() }
        try {
            advance(6)
            val idle = captureRegion(scene, frame++, 20..160, 120..500)

            pointer(scene, frame++, PointerEventType.Press, 120f, 450f, true)
            advance(2)
            pointer(scene, frame++, PointerEventType.Move, 185f, 450f, true)
            advance(2)
            pointer(scene, frame++, PointerEventType.Move, 195f, 510f, true)
            advance(2)
            pointer(scene, frame++, PointerEventType.Release, 195f, 510f, false)
            advance(40)

            val afterCancel = captureRegion(scene, frame++, 20..160, 120..500)
            val diff = afterCancel.indices.count { afterCancel[it] != idle[it] }
            assertTrue(diff < 10, "Diagonal swipe froze halfway instead of rebounding (diff=$diff)")

            // Still on Sample.Button (depth 2)
            assertTrue(backEnabled)
            checkNotNull(invokeBack).invoke()
            advance(30)
            assertTrue(backEnabled)
            checkNotNull(invokeBack).invoke()
            advance(30)
            assertFalse(backEnabled)
        } finally {
            scene.close()
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun draggingOnButtonOrListRowDoesNotActivateAndNextEmptySwipeWorks() {
        var backEnabled = false
        var invokeBack: (() -> Unit)? = null
        val scene = ImageComposeScene(360, 800, density = Density(1f)) {
            Playground(Sample.Button, Language.ZH, initialDark = false) { enabled, action ->
                backEnabled = enabled
                invokeBack = action
            }
        }
        var frame = 0L
        fun advance(count: Int) = repeat(count) { scene.render(frame++ * 16_000_000L).close() }
        try {
            advance(6)
            val idle = captureRegion(scene, frame++, 80..260, 15..65)

            // 1. Drag right starting directly on header back icon button (x=36, y=38)
            pointer(scene, frame++, PointerEventType.Press, 36f, 38f, true)
            advance(2)
            pointer(scene, frame++, PointerEventType.Move, 140f, 38f, true)
            advance(2)
            pointer(scene, frame++, PointerEventType.Move, 220f, 38f, true)
            advance(4)
            val midBackBtnDrag = captureRegion(scene, frame++, 80..260, 15..65)
            assertTrue(
                midBackBtnDrag.indices.count { midBackBtnDrag[it] != idle[it] } < 10,
                "Dragging on header back button must not shift page"
            )
            pointer(scene, frame++, PointerEventType.Release, 220f, 38f, false)
            advance(20)
            assertTrue(backEnabled)

            // 2. Drag right starting directly on demo LiquidButton (x=110, y=195)
            pointer(scene, frame++, PointerEventType.Press, 110f, 195f, true)
            advance(2)
            pointer(scene, frame++, PointerEventType.Move, 200f, 195f, true)
            advance(2)
            pointer(scene, frame++, PointerEventType.Move, 260f, 195f, true)
            advance(4)
            val midBtnDrag = captureRegion(scene, frame++, 80..260, 15..65)
            assertTrue(
                midBtnDrag.indices.count { midBtnDrag[it] != idle[it] } < 10,
                "Dragging on LiquidButton must not activate predictive back"
            )
            pointer(scene, frame++, PointerEventType.Release, 260f, 195f, false)
            advance(20)
            assertTrue(backEnabled)

            // 3. Immediately after, drag right on empty area with same PointerId(1) -> MUST work!
            pointer(scene, frame++, PointerEventType.Press, 160f, 450f, true)
            advance(2)
            pointer(scene, frame++, PointerEventType.Move, 200f, 450f, true)
            advance(2)
            pointer(scene, frame++, PointerEventType.Move, 310f, 450f, true)
            advance(4)
            val revealedFromEmpty = captureRegion(scene, frame++, 20..140, 120..500)
            assertTrue(
                revealedFromEmpty.count { it != 0xFFF5F5F7.toInt() } > 20,
                "Empty-area swipe immediately after button drag must reveal previous page"
            )
            pointer(scene, frame++, PointerEventType.Release, 310f, 450f, false)
            advance(30)

            // Now on Section.Actions category list (depth 1). Dragging directly on a LiquidListRow (x=180, y=170) must NOT go back.
            val listIdle = captureRegion(scene, frame++, 80..260, 15..65)
            pointer(scene, frame++, PointerEventType.Press, 180f, 170f, true)
            advance(2)
            pointer(scene, frame++, PointerEventType.Move, 250f, 170f, true)
            advance(2)
            pointer(scene, frame++, PointerEventType.Move, 320f, 170f, true)
            advance(4)
            val midListDrag = captureRegion(scene, frame++, 80..260, 15..65)
            assertTrue(
                midListDrag.indices.count { midListDrag[it] != listIdle[it] } < 10,
                "Dragging on LiquidListRow must not activate predictive back"
            )
            // Move off the row before releasing so row click doesn't open a child page during the depth assertion.
            pointer(scene, frame++, PointerEventType.Move, 320f, 600f, true)
            advance(2)
            pointer(scene, frame++, PointerEventType.Release, 320f, 600f, false)
            advance(20)
            assertTrue(backEnabled)

            // Exactly 1 back should reach root (depth 0)
            checkNotNull(invokeBack).invoke()
            advance(30)
            assertFalse(backEnabled, "Expected to reach root from depth 1")
        } finally {
            scene.close()
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun predictiveBackHandlerDrivesProgressCancelAndCommit() {
        var backEnabled = false
        var onProgress: ((Float) -> Unit)? = null
        var onCancel: (() -> Unit)? = null
        var onCommit: (() -> Unit)? = null
        var invokeBack: (() -> Unit)? = null
        val scene = ImageComposeScene(360, 800, density = Density(1f)) {
            Playground(
                initial = Sample.Button,
                initialLanguage = Language.ZH,
                initialDark = false,
                predictiveBackHandler = { enabled, progress, cancel, commit ->
                    backEnabled = enabled
                    onProgress = progress
                    onCancel = cancel
                    onCommit = commit
                },
                backHandler = { _, action -> invokeBack = action }
            )
        }
        var frame = 0L
        fun advance(count: Int) = repeat(count) { scene.render(frame++ * 16_000_000L).close() }
        try {
            advance(6)
            assertTrue(backEnabled)
            val idle = captureRegion(scene, frame++, 20..160, 120..500)

            // Progress reveals previous page
            checkNotNull(onProgress).invoke(0.5f)
            advance(4)
            val mid = captureRegion(scene, frame++, 20..160, 120..500)
            assertTrue(mid.indices.count { mid[it] != idle[it] } > 20, "Predictive back progress must reveal previous page")

            // Cancel stays on Sample.Button (depth 2)
            checkNotNull(onCancel).invoke()
            advance(35)
            val restored = captureRegion(scene, frame++, 20..160, 120..500)
            assertTrue(restored.indices.count { restored[it] != idle[it] } < 10, "Cancel must restore current page")

            // Commit moves to depth 1
            checkNotNull(onProgress).invoke(0.6f)
            advance(4)
            checkNotNull(onCommit).invoke()
            advance(35)
            assertTrue(backEnabled)
            checkNotNull(invokeBack).invoke()
            advance(35)
            assertFalse(backEnabled, "Commit should have popped to depth 1 so one more back reaches root")
        } finally {
            scene.close()
        }
    }
}
