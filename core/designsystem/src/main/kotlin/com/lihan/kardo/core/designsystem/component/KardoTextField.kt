package com.lihan.kardo.core.designsystem.component

import android.content.res.Configuration
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lihan.kardo.core.designsystem.modifier.tactileShadow
import com.lihan.kardo.core.designsystem.theme.KardoTheme

/**
 * Tactile Neo-Pop text field wrapping Material 3 [OutlinedTextField].
 * Switches to focus tint + 2dp hard shadow when focused, and danger tint on error.
 */
@Composable
fun KardoTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    isMono: Boolean = false,
    isError: Boolean = false,
    errorMessage: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    trailingIcon: @Composable (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() }
) {
    val colors = KardoTheme.colors
    val shapes = KardoTheme.shapes
    val typography = KardoTheme.typography
    val elevation = KardoTheme.elevation
    val spacing = KardoTheme.spacing

    val isFocused by interactionSource.collectIsFocusedAsState()
    val textStyle = (if (isMono) typography.inputMono else typography.input).copy(
        color = if (enabled) colors.textPrimary else colors.textMuted
    )

    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .tactileShadow(
                    offset = if (enabled && isFocused) elevation.control else elevation.none,
                    shape = shapes.sm,
                    color = colors.shadow
                ),
            enabled = enabled,
            textStyle = textStyle,
            placeholder = placeholder?.let { hint ->
                {
                    Text(
                        text = hint,
                        style = if (isMono) typography.inputMono else typography.input,
                        color = colors.textMuted
                    )
                }
            },
            trailingIcon = trailingIcon,
            isError = isError,
            singleLine = singleLine,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            interactionSource = interactionSource,
            shape = shapes.sm,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = if (isError) colors.accentDangerTint else colors.surfaceFocus,
                unfocusedContainerColor = if (isError) colors.accentDangerTint else colors.surfaceCanvas,
                disabledContainerColor = colors.surfaceDisabled,
                errorContainerColor = colors.accentDangerTint,
                focusedBorderColor = colors.border,
                unfocusedBorderColor = colors.border,
                disabledBorderColor = colors.borderDisabled,
                errorBorderColor = colors.border,
                focusedTextColor = colors.textPrimary,
                unfocusedTextColor = colors.textPrimary,
                disabledTextColor = colors.textMuted,
                errorTextColor = colors.textPrimary,
                cursorColor = colors.textPrimary
            )
        )

        if (isError && !errorMessage.isNullOrBlank()) {
            Text(
                text = errorMessage,
                style = typography.listSub,
                color = colors.textPrimary,
                modifier = Modifier.padding(top = spacing.xs, start = spacing.xs)
            )
        }
    }
}

@Preview(name = "Default Light", showBackground = true)
@Composable
private fun KardoTextFieldDefaultLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoTextField(
                value = "7-ELEVEN 會員",
                onValueChange = {},
                placeholder = "名稱（例：手機條碼）",
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Preview(name = "Default Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun KardoTextFieldDefaultDarkPreview() {
    KardoTheme(darkTheme = true) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoTextField(
                value = "7-ELEVEN 會員",
                onValueChange = {},
                placeholder = "名稱（例：手機條碼）",
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Preview(name = "Placeholder Light", showBackground = true)
@Composable
private fun KardoTextFieldPlaceholderLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoTextField(
                value = "",
                onValueChange = {},
                placeholder = "條碼內容（有加 / 自動視為載具）",
                isMono = true,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Preview(name = "Mono Value Light", showBackground = true)
@Composable
private fun KardoTextFieldMonoLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoTextField(
                value = "/7K9P2M8",
                onValueChange = {},
                isMono = true,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Preview(name = "Error Light", showBackground = true)
@Composable
private fun KardoTextFieldErrorLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoTextField(
                value = "INVALID",
                onValueChange = {},
                isMono = true,
                isError = true,
                errorMessage = "條碼格式不正確",
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Preview(name = "Error Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun KardoTextFieldErrorDarkPreview() {
    KardoTheme(darkTheme = true) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoTextField(
                value = "INVALID",
                onValueChange = {},
                isMono = true,
                isError = true,
                errorMessage = "條碼格式不正確",
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Preview(name = "Disabled Light", showBackground = true)
@Composable
private fun KardoTextFieldDisabledLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoTextField(
                value = "/7K9P2M8",
                onValueChange = {},
                enabled = false,
                isMono = true,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}
