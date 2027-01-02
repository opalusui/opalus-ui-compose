package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.RoundedRectangle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassStyle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassSurface
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidBackdrop
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidColorScheme

/**
 * iOS 26/27 Liquid Glass multi-line text editor aligned with SwiftUI `TextEditor`.
 *
 * Renders a concentric [RoundedRectangle] Liquid Glass surface with focus ring glow,
 * placeholder hint, optional character counter, and automatic [LocalLiquidAccessibility] fallback.
 */
@Composable
fun LiquidTextEditor(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    label: String? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    minHeight: Dp = 112.dp,
    maxHeight: Dp = 240.dp,
    cornerRadius: Dp = 20.dp,
    characterLimit: Int? = null,
    textStyle: TextStyle = LocalTextStyle.current.copy(fontSize = 15.sp, lineHeight = 22.sp),
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    surfaceStyle: LiquidGlassStyle? = null
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current
    var isFocused by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    val resolvedStyle = surfaceStyle ?: LiquidGlassDefaults.regular(isDark = isDark)
    val shape = RoundedRectangle(cornerRadius)
    val focusBorderColorState = animateColorAsState(
        targetValue = if (isFocused) scheme.accent.copy(alpha = 0.72f) else Color.Transparent,
        animationSpec = tween(durationMillis = 180),
        label = "LiquidTextEditorFocusRing"
    )

    Column(
        modifier = modifier.alpha(if (enabled) 1f else 0.45f),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (label != null) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = scheme.onGlassSecondary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        LiquidGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeight, max = maxHeight)
                .drawWithContent {
                    drawContent()
                    val c = focusBorderColorState.value
                    if (c.alpha > 0.001f) {
                        drawOutline(
                            outline = shape.createOutline(size, layoutDirection, this),
                            color = c,
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }
                }
                .pointerInput(enabled) {
                    if (!enabled) return@pointerInput
                    detectTapGestures {
                        focusRequester.requestFocus()
                    }
                },
            backdrop = backdrop,
            shape = shape,
            style = resolvedStyle,
            contentColor = scheme.onGlass,
            accessibility = accessibility,
            contentAlignment = Alignment.TopStart,
            isolateBackdrop = true
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(modifier = Modifier.fillMaxWidth().heightIn(min = minHeight - 40.dp)) {
                    if (value.isEmpty() && placeholder.isNotEmpty()) {
                        Text(
                            text = placeholder,
                            style = textStyle.copy(color = scheme.onGlassSecondary.copy(alpha = 0.65f))
                        )
                    }
                    val editorState = rememberSyncedTextFieldState(value, onValueChange, maxLength = characterLimit)
                    BasicTextField(
                        state = editorState,
                        enabled = enabled,
                        readOnly = readOnly,
                        textStyle = textStyle.copy(color = scheme.onGlass),
                        cursorBrush = SolidColor(scheme.accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = minHeight - 40.dp)
                            .focusRequester(focusRequester)
                            .onFocusChanged { isFocused = it.isFocused }
                    )
                }

                if (characterLimit != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        val isNearLimit = value.length >= (characterLimit * 0.9f).toInt()
                        Text(
                            text = "${value.length} / $characterLimit",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isNearLimit) scheme.destructive else scheme.onGlassSecondary.copy(alpha = 0.72f)
                        )
                    }
                }
            }
        }
    }
}
