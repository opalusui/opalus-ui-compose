package io.github.opalusui

class WasmPlatform: Platform {
    override val name: String = "Web with Kotlin/Wasm"
}

actual fun getPlatform(): Platform = WasmPlatform()

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
@JsFun("""(filename, content, mimeType) => {
    const blob = new Blob([content], { type: mimeType });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = filename;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    URL.revokeObjectURL(url);
}""")
private external fun jsDownloadFile(filename: String, content: String, mimeType: String)

actual fun downloadFile(filename: String, content: String, mimeType: String) {
    jsDownloadFile(filename, content, mimeType)
}

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
actual fun plainTextClipEntry(text: String): androidx.compose.ui.platform.ClipEntry =
    androidx.compose.ui.platform.ClipEntry.withPlainText(text)