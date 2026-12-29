package io.github.opalusui

import androidx.compose.ui.platform.ClipEntry

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

expect fun downloadFile(filename: String, content: String, mimeType: String = "text/html")

expect fun plainTextClipEntry(text: String): ClipEntry