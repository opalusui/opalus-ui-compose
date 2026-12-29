package io.github.opalusui


class JVMPlatform: Platform {
    override val name: String = "Java ${System.getProperty("java.version")}"
}

actual fun getPlatform(): Platform = JVMPlatform()

actual fun downloadFile(filename: String, content: String, mimeType: String) {
    try {
        val file = java.io.File(filename)
        file.writeText(content)
    } catch (_: Exception) {}
}

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
actual fun plainTextClipEntry(text: String): androidx.compose.ui.platform.ClipEntry =
    androidx.compose.ui.platform.ClipEntry(java.awt.datatransfer.StringSelection(text))