package io.github.opalusui.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf

/**
 * Supported display languages for the Opalus UI Docs application:
 * Chinese (Simplified), Japanese, Korean, and English.
 */
enum class DocsLanguage(
    val code: String,
    val shortLabel: String,
    val nativeName: String
) {
    ZH("zh", "中", "中文"),
    JA("ja", "日", "日本語"),
    KO("ko", "한", "한국어"),
    EN("en", "EN", "English")
}

val LocalDocsLanguage = compositionLocalOf { DocsLanguage.ZH }

fun DocsLanguage.pick(
    en: String,
    zh: String,
    ja: String,
    ko: String
): String = when (this) {
    DocsLanguage.EN -> en
    DocsLanguage.ZH -> zh
    DocsLanguage.JA -> ja
    DocsLanguage.KO -> ko
}

@Composable
fun l10n(
    en: String,
    zh: String,
    ja: String,
    ko: String
): String = LocalDocsLanguage.current.pick(en = en, zh = zh, ja = ja, ko = ko)
