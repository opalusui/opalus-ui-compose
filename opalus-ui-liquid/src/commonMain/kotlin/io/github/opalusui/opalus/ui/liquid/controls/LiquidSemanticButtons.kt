package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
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
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    content: (@Composable RowScope.() -> Unit)? = null
) {
    LiquidButton(
        onClick = onShare,
        modifier = modifier,
        style = style,
        size = size,
        backdrop = backdrop
    ) {
        if (content != null) {
            content()
        } else {
            LiquidGlyphShare(size = 15.dp)
            Text(label, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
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
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    content: (@Composable (isEditing: Boolean) -> Unit)? = null
) {
    val baseColors = LiquidButtonDefaults.colors()
    val animatedSurface by animateColorAsState(
        targetValue = if (isEditing) baseColors.prominentSurface else baseColors.glassSurface,
        animationSpec = tween(220),
        label = "LiquidEditButtonSurface"
    )
    val animatedBorder by animateColorAsState(
        targetValue = if (isEditing) baseColors.prominentBorderColor else baseColors.borderColor,
        animationSpec = tween(220),
        label = "LiquidEditButtonBorder"
    )
    val animatedContent by animateColorAsState(
        targetValue = if (isEditing) baseColors.prominentContentColor else baseColors.contentColor,
        animationSpec = tween(220),
        label = "LiquidEditButtonContent"
    )
    val resolvedColors = if (style == null) {
        baseColors.copy(
            glassSurface = animatedSurface,
            borderColor = animatedBorder,
            contentColor = animatedContent
        )
    } else {
        baseColors
    }

    LiquidButton(
        onClick = { onToggle(!isEditing) },
        modifier = modifier,
        style = style ?: LiquidButtonStyle.Glass,
        size = size,
        backdrop = backdrop,
        colors = resolvedColors
    ) {
        AnimatedContent(
            targetState = isEditing,
            contentAlignment = Alignment.Center,
            transitionSpec = {
                (fadeIn(tween(200)) togetherWith fadeOut(tween(150)))
                    .using(SizeTransform(clip = false) { _, _ -> tween(200) })
            },
            label = "LiquidEditButtonContentFade"
        ) { editing ->
            if (content != null) {
                content(editing)
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (editing) {
                        LiquidGlyphCheck(size = 14.dp)
                    } else {
                        LiquidGlyphEdit(size = 14.dp)
                    }
                    Text(
                        text = if (editing) "Done" else "Edit",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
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
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    content: (@Composable RowScope.() -> Unit)? = null
) {
    LiquidButton(
        onClick = onPaste,
        modifier = modifier,
        style = style,
        size = size,
        backdrop = backdrop
    ) {
        if (content != null) {
            content()
        } else {
            LiquidGlyphPaste(size = 15.dp)
            Text(label, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}
