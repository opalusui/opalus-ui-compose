package io.github.opalusui.opalus.ui.material3.drawer

import io.github.opalusui.opalus.ui.surface.SurfaceController

/**
 * Extension property to access drawer functionality from a SurfaceController.
 *
 * Usage:
 * ```kotlin
 * val controller = useSurface()
 * controller.drawers.custom { close ->
 *     Text("Drawer content")
 *     Button(onClick = { close("result") }) { Text("Close") }
 * }
 * ```
 */
val SurfaceController.drawers: Drawers
    get() = Drawers(this)

/**
 * Wrapper class that provides drawer-related functions on a SurfaceController.
 */
class Drawers(internal val controller: SurfaceController)
