package com.lihan.kardo.core.designsystem.component

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lihan.kardo.core.designsystem.R
import com.lihan.kardo.core.designsystem.icon.KardoIcons
import com.lihan.kardo.core.designsystem.modifier.tactileBorderedSurface
import com.lihan.kardo.core.designsystem.theme.KardoTheme

/**
 * Tactile Neo-Pop checkbox (`26dp` visual box with `48dp` minimum interactive touch target).
 */
@Composable
fun KardoCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = KardoTheme.colors
    val shapes = KardoTheme.shapes
    val borderWidth = KardoTheme.borderWidth

    val stateDescription = stringResource(
        if (checked) R.string.cd_checkbox_checked else R.string.cd_checkbox_unchecked
    )
    val containerColor = when {
        !enabled -> colors.surfaceDisabled
        checked -> colors.accentSuccess
        else -> colors.surfaceElevated
    }
    val borderColor = if (enabled) colors.border else colors.borderDisabled
    val checkTint = if (enabled) colors.textOnCandy else colors.textMuted

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .semantics {
                role = Role.Checkbox
                contentDescription = stateDescription
            },
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
            Surface(
                onClick = { onCheckedChange(!checked) },
                enabled = enabled,
                shape = shapes.xs,
                color = Color.Transparent,
                modifier = Modifier
                    .size(26.dp)
                    .tactileBorderedSurface(
                        containerColor = containerColor,
                        borderColor = borderColor,
                        borderWidth = borderWidth.default,
                        shape = shapes.xs
                    )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (checked) {
                        Icon(
                            painter = KardoIcons.Check,
                            contentDescription = null,
                            tint = checkTint,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Unchecked Light", showBackground = true)
@Composable
private fun KardoCheckboxUncheckedLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoCheckbox(
                checked = false,
                onCheckedChange = {},
                modifier = Modifier.padding(8.dp)
            )
        }
    }
}

@Preview(name = "Checked Light", showBackground = true)
@Composable
private fun KardoCheckboxCheckedLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoCheckbox(
                checked = true,
                onCheckedChange = {},
                modifier = Modifier.padding(8.dp)
            )
        }
    }
}

@Preview(name = "Checked Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun KardoCheckboxCheckedDarkPreview() {
    KardoTheme(darkTheme = true) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoCheckbox(
                checked = true,
                onCheckedChange = {},
                modifier = Modifier.padding(8.dp)
            )
        }
    }
}

@Preview(name = "Unchecked Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun KardoCheckboxUncheckedDarkPreview() {
    KardoTheme(darkTheme = true) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoCheckbox(
                checked = false,
                onCheckedChange = {},
                modifier = Modifier.padding(8.dp)
            )
        }
    }
}
