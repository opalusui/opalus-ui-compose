package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.Capsule
import com.kyant.shapes.RoundedRectangle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassSurface
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidSensoryFeedback
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidBackdrop
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidColorScheme
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidHapticSource
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidHapticsController

/**
 * Shape & surface style aligned with SwiftUI `TextFieldStyle`.
 */
enum class LiquidTextFieldStyle {
    /** Pill-shaped Liquid Glass input capsule (default iOS 26 floating style). */
    Capsule,

    /** Rounded-rectangle Liquid Glass input matching `.roundedBorder` / multi-line fields. */
    RoundedBorder,

    /** High-transparency Clear glass field over vivid media. */
    Clear,

    /** 100% opaque native iOS solid form field (`Color(.secondarySystemGroupedBackground)`). */
    Solid
}

/**
 * Floating Liquid Glass text input aligned with SwiftUI `TextField` on iOS 26/27.
 * Supports label, placeholder, leading/trailing accessories, clear button, validation error text,
 * `onSubmit`, `onFocusChanged`, and full RGB `tint`.
 */
@Composable
internal fun rememberSyncedTextFieldState(
    value: String,
    onValueChange: (String) -> Unit,
    maxLength: Int? = null
): TextFieldState {
    val state = rememberTextFieldState(initialText = value)
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val latestValue by rememberUpdatedState(value)

    LaunchedEffect(value) {
        if (state.text.toString() != value) {
            state.setTextAndPlaceCursorAtEnd(value)
        }
    }

    LaunchedEffect(state, maxLength) {
        snapshotFlow { state.text.toString() }.collect { current ->
            val clamped = if (maxLength != null && current.length > maxLength) {
                current.take(maxLength)
            } else {
                current
            }
            if (clamped != current) {
                state.setTextAndPlaceCursorAtEnd(clamped)
            }
            if (clamped != latestValue) {
                latestOnValueChange(clamped)
            }
        }
    }
    return state
}

@Composable
fun LiquidTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    label: String? = null,
    errorText: String? = null,
    style: LiquidTextFieldStyle = LiquidTextFieldStyle.Capsule,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 5,
    showClearButton: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    outputTransformation: OutputTransformation? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
    onSubmit: ((String) -> Unit)? = null,
    onFocusChanged: ((Boolean) -> Unit)? = null,
    minHeight: Dp = 44.dp,
    tint: Color = Color.Unspecified,
    backdrop: Backdrop = LocalLiquidBackdrop.current
) {
    LiquidTextFieldImpl(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = placeholder,
        label = label,
        errorText = errorText,
        style = style,
        enabled = enabled,
        readOnly = readOnly,
        singleLine = singleLine,
        maxLines = maxLines,
        showClearButton = showClearButton,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        outputTransformation = outputTransformation,
        isSecure = false,
        revealed = false,
        keyboardOptions = keyboardOptions,
        onSubmit = onSubmit,
        onFocusChanged = onFocusChanged,
        minHeight = minHeight,
        tint = tint,
        backdrop = backdrop
    )
}

@Composable
private fun LiquidTextFieldImpl(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier,
    placeholder: String,
    label: String?,
    errorText: String?,
    style: LiquidTextFieldStyle,
    enabled: Boolean,
    readOnly: Boolean,
    singleLine: Boolean,
    maxLines: Int,
    showClearButton: Boolean,
    leadingIcon: (@Composable () -> Unit)?,
    trailingIcon: (@Composable () -> Unit)?,
    outputTransformation: OutputTransformation?,
    isSecure: Boolean,
    revealed: Boolean,
    keyboardOptions: KeyboardOptions,
    onSubmit: ((String) -> Unit)?,
    onFocusChanged: ((Boolean) -> Unit)?,
    minHeight: Dp,
    tint: Color,
    backdrop: Backdrop
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current
    val haptics = LocalLiquidHapticsController.current
    val activeTint = if (tint != Color.Unspecified) tint else scheme.accent
    var isFocused by remember { mutableStateOf(false) }

    val hasError = !errorText.isNullOrBlank()
    val targetBorder = when {
        hasError -> scheme.destructive.copy(alpha = 0.72f)
        isFocused -> activeTint.copy(alpha = 0.45f)
        else -> scheme.glassBorder
    }
    val animatedBorder by animateColorAsState(
        targetValue = targetBorder,
        animationSpec = spring(stiffness = 420f),
        label = "LiquidTextFieldBorder"
    )

    val fieldShape = when (style) {
        LiquidTextFieldStyle.Capsule -> if (singleLine) Capsule() else RoundedRectangle(18.dp)
        LiquidTextFieldStyle.RoundedBorder, LiquidTextFieldStyle.Solid -> RoundedRectangle(14.dp)
        LiquidTextFieldStyle.Clear -> Capsule()
    }

    val glassStyle = when (style) {
        LiquidTextFieldStyle.Clear -> LiquidGlassDefaults.clear(
            isDark = isDark,
            interactive = true,
            borderColor = animatedBorder
        )
        LiquidTextFieldStyle.Solid -> LiquidGlassDefaults.solid(
            isDark = isDark,
            borderColor = if (hasError || isFocused) animatedBorder else if (!isDark) Color.Black.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.14f)
        )
        else -> LiquidGlassDefaults.regular(
            isDark = isDark,
            interactive = true,
            borderColor = animatedBorder
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (label != null) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (hasError) scheme.destructive else scheme.onGlassSecondary,
                modifier = Modifier.padding(start = 6.dp)
            )
        }

        LiquidGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeight),
            backdrop = backdrop,
            shape = fieldShape,
            style = glassStyle,
            contentColor = scheme.onGlass,
            accessibility = accessibility,
            contentAlignment = Alignment.CenterStart,
            isolateBackdrop = true
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (leadingIcon != null) {
                    Box(contentAlignment = Alignment.Center) {
                        leadingIcon()
                    }
                }

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (value.isEmpty() && placeholder.isNotEmpty()) {
                        Text(
                            text = placeholder,
                            fontSize = 15.sp,
                            color = scheme.onGlassSecondary.copy(alpha = 0.68f),
                            maxLines = if (singleLine) 1 else maxLines
                        )
                    }
                    val textFieldState = rememberSyncedTextFieldState(value, onValueChange)
                    val resolvedTextStyle = TextStyle(
                        color = if (enabled) scheme.onGlass else scheme.onGlassSecondary.copy(alpha = 0.45f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Normal
                    )
                    val cursorBrush = SolidColor(if (hasError) scheme.destructive else activeTint)
                    val inputModifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged {
                            isFocused = it.isFocused
                            onFocusChanged?.invoke(it.isFocused)
                        }
                    if (isSecure) {
                        BasicSecureTextField(
                            state = textFieldState,
                            enabled = enabled,
                            readOnly = readOnly,
                            textObfuscationMode = if (revealed) TextObfuscationMode.Visible else TextObfuscationMode.Hidden,
                            textStyle = resolvedTextStyle,
                            cursorBrush = cursorBrush,
                            keyboardOptions = keyboardOptions,
                            onKeyboardAction = { onSubmit?.invoke(textFieldState.text.toString()) },
                            modifier = inputModifier
                        )
                    } else {
                        BasicTextField(
                            state = textFieldState,
                            enabled = enabled,
                            readOnly = readOnly,
                            lineLimits = if (singleLine) TextFieldLineLimits.SingleLine else TextFieldLineLimits.MultiLine(maxHeightInLines = maxLines),
                            outputTransformation = outputTransformation,
                            textStyle = resolvedTextStyle,
                            cursorBrush = cursorBrush,
                            keyboardOptions = keyboardOptions,
                            onKeyboardAction = { onSubmit?.invoke(textFieldState.text.toString()) },
                            modifier = inputModifier
                        )
                    }
                }

                if (showClearButton && value.isNotEmpty() && enabled && !readOnly) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(
                                if (isDark) Color.White.copy(alpha = 0.20f)
                                else Color.Black.copy(alpha = 0.12f)
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                haptics.perform(LiquidHapticSource.Button, LiquidSensoryFeedback.Selection)
                                onValueChange("")
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(7.dp)) {
                            val stroke = 1.5.dp.toPx()
                            drawLine(scheme.onGlass, Offset(0f, 0f), Offset(size.width, size.height), stroke, StrokeCap.Round)
                            drawLine(scheme.onGlass, Offset(size.width, 0f), Offset(0f, size.height), stroke, StrokeCap.Round)
                        }
                    }
                }

                if (trailingIcon != null) {
                    Box(contentAlignment = Alignment.Center) {
                        trailingIcon()
                    }
                }
            }
        }

        if (!errorText.isNullOrBlank()) {
            Text(
                text = errorText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = scheme.destructive,
                modifier = Modifier.padding(start = 6.dp)
            )
        }
    }
}

/**
 * Password / secret input aligned with SwiftUI `SecureField`.
 * Masks characters with `PasswordVisualTransformation` and provides a built-in reveal toggle.
 */
@Composable
fun LiquidSecureField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Password",
    label: String? = null,
    errorText: String? = null,
    style: LiquidTextFieldStyle = LiquidTextFieldStyle.Capsule,
    enabled: Boolean = true,
    allowRevealToggle: Boolean = true,
    onSubmit: ((String) -> Unit)? = null,
    onFocusChanged: ((Boolean) -> Unit)? = null,
    tint: Color = Color.Unspecified,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    leadingIcon: (@Composable () -> Unit)? = null,
    revealToggle: (@Composable (revealed: Boolean, onToggle: () -> Unit) -> Unit)? = null
) {
    val scheme = LocalLiquidColorScheme.current
    val haptics = LocalLiquidHapticsController.current
    var revealed by remember { mutableStateOf(false) }
    val toggleReveal = {
        haptics.perform(LiquidHapticSource.Button, LiquidSensoryFeedback.Selection)
        revealed = !revealed
    }

    LiquidTextFieldImpl(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = placeholder,
        label = label,
        errorText = errorText,
        style = style,
        enabled = enabled,
        readOnly = false,
        singleLine = true,
        maxLines = 1,
        showClearButton = false,
        leadingIcon = leadingIcon,
        trailingIcon = if (allowRevealToggle) {
            {
                if (revealToggle != null) {
                    revealToggle(revealed, toggleReveal)
                } else {
                    Text(
                        text = if (revealed) "Hide" else "Show",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (tint != Color.Unspecified) tint else scheme.onGlassSecondary,
                        modifier = Modifier.clickable(
                            enabled = enabled,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            toggleReveal()
                        }
                    )
                }
            }
        } else {
            null
        },
        outputTransformation = null,
        isSecure = true,
        revealed = revealed,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done
        ),
        onSubmit = onSubmit,
        onFocusChanged = onFocusChanged,
        minHeight = 44.dp,
        tint = tint,
        backdrop = backdrop
    )
}
