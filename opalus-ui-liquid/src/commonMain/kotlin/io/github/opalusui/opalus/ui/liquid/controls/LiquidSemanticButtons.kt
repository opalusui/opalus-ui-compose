package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidBackdrop

/**
 * Semantic hyperlink button aligned with SwiftUI `Link`. Delegates directly to [LiquidButton].
 */
@Composable
fun LiquidLink(
    label: String,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    style: LiquidButtonStyle = LiquidButtonStyle.Plain,
    size: LiquidButtonSize = LiquidButtonSize.Small,
    backdrop: Backdrop = LocalLiquidBackdrop.current
) {
    LiquidButton(
        onClick = onOpen,
        modifier = modifier,
        style = style,
        size = size,
        backdrop = backdrop
    ) {
        Text(label, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        LiquidGlyphOpenInNew(size = 14.dp)
    }
}

/**
 * Semantic share action button aligned with SwiftUI `ShareLink`. Delegates directly to [LiquidButton].
 */
@Composable
fun LiquidShareLink(
    label: String = "Share",
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
    style: LiquidButtonStyle = LiquidButtonStyle.Glass,
    size: LiquidButtonSize = LiquidButtonSize.Small,
    backdrop: Backdrop = LocalLiquidBackdrop.current
) {
    LiquidButton(
        onClick = onShare,
        modifier = modifier,
        style = style,
        size = size,
        backdrop = backdrop
    ) {
        LiquidGlyphShare(size = 15.dp)
        Text(label, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

/**
 * Semantic edit-mode toggle button aligned with SwiftUI `EditButton`.
 * Delegates directly to [LiquidButton], switching between `"Edit"` and prominent `"Done"`.
 */
@Composable
fun LiquidEditButton(
    isEditing: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    style: LiquidButtonStyle? = null,
    size: LiquidButtonSize = LiquidButtonSize.Small,
    backdrop: Backdrop = LocalLiquidBackdrop.current
) {
    LiquidButton(
        onClick = { onToggle(!isEditing) },
        modifier = modifier,
        style = style ?: if (isEditing) LiquidButtonStyle.GlassProminent else LiquidButtonStyle.Glass,
        size = size,
        backdrop = backdrop
    ) {
        if (isEditing) {
            LiquidGlyphCheck(size = 14.dp)
        } else {
            LiquidGlyphEdit(size = 14.dp)
        }
        Text(
            text = if (isEditing) "Done" else "Edit",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/**
 * Semantic clipboard paste button aligned with SwiftUI `PasteButton`.
 * Delegates directly to [LiquidButton].
 */
@Composable
fun LiquidPasteButton(
    onPaste: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Paste",
    style: LiquidButtonStyle = LiquidButtonStyle.Tinted,
    size: LiquidButtonSize = LiquidButtonSize.Small,
    backdrop: Backdrop = LocalLiquidBackdrop.current
) {
    LiquidButton(
        onClick = onPaste,
        modifier = modifier,
        style = style,
        size = size,
        backdrop = backdrop
    ) {
        LiquidGlyphPaste(size = 15.dp)
        Text(label, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}
