package io.github.opalusui

import platform.UIKit.UIDevice

class IOSPlatform: Platform {
    override val name: String = UIDevice.currentDevice.systemName() + " " + UIDevice.currentDevice.systemVersion
}

actual fun getPlatform(): Platform = IOSPlatform()

actual fun downloadFile(filename: String, content: String, mimeType: String) {}

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
actual fun plainTextClipEntry(text: String): androidx.compose.ui.platform.ClipEntry =
    androidx.compose.ui.platform.ClipEntry.withPlainText(text)