package io.github.opalusui

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import kotlinx.browser.window

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val query = window.location.search.removePrefix("?").split("&").associate {
        val pair = it.split("=", limit = 2)
        pair.first() to pair.getOrElse(1) { "" }
    }
    ComposeViewport { LiveComposeDemo(query["id"], query["bg"], query["lang"]) }
}
