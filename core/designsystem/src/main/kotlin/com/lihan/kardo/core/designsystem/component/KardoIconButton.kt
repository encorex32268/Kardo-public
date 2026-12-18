package com.lihan.kardo.core.designsystem.component

import android.content.res.Configuration
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lihan.kardo.core.designsystem.R
import com.lihan.kardo.core.designsystem.icon.KardoIcons
import com.lihan.kardo.core.designsystem.modifier.tactileBorderedSurface
import com.lihan.kardo.core.designsystem.modifier.tactilePressEffect
import com.lihan.kardo.core.designsystem.theme.KardoTheme

/**
 * Tactile Neo-Pop icon button wrapping Material 3 [FilledTonalIconButton].
 * Separates the 48dp minimum touch target from the 40dp visual surface so the
 * hard offset shadow hugs the 40dp visual box without expanding to 48dp.
 */
@Composable
fun KardoIconButton(
    onClick: () -> Unit,
    icon: Painter,
    contentDescription: String,
    modifier: Modifier = Modifier,
    containerColor: Color = KardoTheme.colors.surfaceElevated,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() }
) {
    val colors = KardoTheme.colors
    val shapes = KardoTheme.shapes
    val borderWidth = KardoTheme.borderWidth
    val elevation = KardoTheme.elevation

    val isPressed by interactionSource.collectIsPressedAsState()
    val pressTranslation by animateDpAsState(
        targetValue = if (enabled && isPressed) elevation.control else elevation.none,
        animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing),
        label = "kardo_icon_btn_translation"
    )
    val shadowOffset by animateDpAsState(
        targetValue = if (enabled && !isPressed) elevation.control else elevation.none,
        animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing),
        label = "kardo_icon_btn_shadow"
    )

    val resolvedContainerColor = if (enabled) containerColor else colors.surfaceDisabled
    val borderColor = if (enabled) colors.border else colors.borderDisabled
    val resolvedContentColor = when {
        !enabled -> colors.textMuted
        containerColor == colors.surfaceElevated || containerColor == colors.surfaceCanvas -> colors.textPrimary
        else -> colors.textOnCandy
    }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
            FilledTonalIconButton(
                onClick = onClick,
                modifier = Modifier
                    .size(40.dp)
                    .tactilePressEffect(
                        translationXProvider = { pressTranslation },
                        shadowOffsetProvider = { shadowOffset },
                        shape = shapes.md,
                        shadowColor = colors.shadow
                    )
                    .tactileBorderedSurface(
                        containerColor = resolvedContainerColor,
                        borderColor = borderColor,
                        borderWidth = borderWidth.default,
                        shape = shapes.md
                    ),
                enabled = enabled,
                shape = shapes.md,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = Color.Transparent,
                    contentColor = resolvedContentColor,
                    disabledContainerColor = Color.Transparent,
                    disabledContentColor = colors.textMuted
                ),
                interactionSource = interactionSource
            ) {
                Icon(
                    painter = icon,
                    contentDescription = contentDescription,
                    tint = resolvedContentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Preview(name = "Default Light", showBackground = true)
@Composable
private fun KardoIconButtonLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoIconButton(
                onClick = {},
                icon = KardoIcons.ArrowBack,
                contentDescription = stringResource(R.string.cd_back),
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Preview(name = "Default Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun KardoIconButtonDarkPreview() {
    KardoTheme(darkTheme = true) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoIconButton(
                onClick = {},
                icon = KardoIcons.ArrowBack,
                contentDescription = stringResource(R.string.cd_back),
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Preview(name = "Tinted Light", showBackground = true)
@Composable
private fun KardoIconButtonTintedLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoIconButton(
                onClick = {},
                icon = KardoIcons.Delete,
                contentDescription = stringResource(R.string.cd_delete),
                containerColor = KardoTheme.colors.accentDanger,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Preview(name = "Disabled Light", showBackground = true)
@Composable
private fun KardoIconButtonDisabledLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoIconButton(
                onClick = {},
                icon = KardoIcons.Edit,
                contentDescription = stringResource(R.string.cd_edit),
                enabled = false,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Preview(name = "Disabled Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun KardoIconButtonDisabledDarkPreview() {
    KardoTheme(darkTheme = true) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoIconButton(
                onClick = {},
                icon = KardoIcons.Edit,
                contentDescription = stringResource(R.string.cd_edit),
                enabled = false,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}
