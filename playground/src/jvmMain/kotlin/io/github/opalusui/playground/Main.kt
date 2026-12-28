package io.github.opalusui.playground

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.*

fun main() = application {
    Window(::exitApplication, title = "Opalus · UI Components Playground",
        state = rememberWindowState(width = 1160.dp, height = 800.dp)) {
        Playground()
    }
}
