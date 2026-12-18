package com.lihan.kardo.core.designsystem.component

import android.content.res.Configuration
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lihan.kardo.core.designsystem.R
import com.lihan.kardo.core.designsystem.icon.KardoIcons
import com.lihan.kardo.core.designsystem.modifier.dashedBorder
import com.lihan.kardo.core.designsystem.modifier.tactileBorderedSurface
import com.lihan.kardo.core.designsystem.modifier.tactilePressEffect
import com.lihan.kardo.core.designsystem.theme.KardoTheme

enum class KardoButtonVariant {
    Primary,
    Secondary,
    Success,
    Danger,
    Info,
    Preview,
    Dashed
}

enum class KardoButtonSize {
    Small,
    Medium
}

private const val TACTILE_PRESS_DURATION_MS = 100

/**
 * Tactile Neo-Pop button built on Material 3 [Button] / [OutlinedButton] with
 * zero-blur hard shadow and physical press displacement.
 */
@Composable
fun KardoButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: KardoButtonVariant = KardoButtonVariant.Primary,
    size: KardoButtonSize = KardoButtonSize.Medium,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable RowScope.() -> Unit
) {
    val colors = KardoTheme.colors
    val shapes = KardoTheme.shapes
    val borderWidth = KardoTheme.borderWidth
    val elevation = KardoTheme.elevation
    val spacing = KardoTheme.spacing

    val isPressed by interactionSource.collectIsPressedAsState()
    val shape = when (size) {
        KardoButtonSize.Small -> shapes.sm
        KardoButtonSize.Medium -> shapes.md
    }

    val containerColor = when {
        !enabled -> colors.surfaceDisabled
        variant == KardoButtonVariant.Primary -> colors.accentPrimary
        variant == KardoButtonVariant.Secondary -> colors.surfaceElevated
        variant == KardoButtonVariant.Success -> colors.accentSuccess
        variant == KardoButtonVariant.Danger -> colors.accentDanger
        variant == KardoButtonVariant.Info -> colors.accentInfo
        variant == KardoButtonVariant.Preview -> colors.accentPreview
        variant == KardoButtonVariant.Dashed -> colors.surfaceMuted
        else -> colors.accentPrimary
    }

    val contentColor = when {
        !enabled -> colors.textMuted
        variant == KardoButtonVariant.Secondary || variant == KardoButtonVariant.Dashed -> colors.textPrimary
        else -> colors.textOnCandy
    }

    val borderColor = if (enabled) colors.border else colors.borderDisabled
    val hasShadow = enabled && variant != KardoButtonVariant.Dashed

    val pressTranslation by animateDpAsState(
        targetValue = if (enabled && isPressed) elevation.control else elevation.none,
        animationSpec = tween(durationMillis = TACTILE_PRESS_DURATION_MS, easing = FastOutSlowInEasing),
        label = "kardo_button_translation"
    )
    val shadowOffset by animateDpAsState(
        targetValue = if (hasShadow && !isPressed) elevation.control else elevation.none,
        animationSpec = tween(durationMillis = TACTILE_PRESS_DURATION_MS, easing = FastOutSlowInEasing),
        label = "kardo_button_shadow"
    )

    val contentPadding = when (size) {
        KardoButtonSize.Small -> PaddingValues(horizontal = spacing.lg, vertical = spacing.sm)
        KardoButtonSize.Medium -> PaddingValues(horizontal = spacing.xl, vertical = spacing.mdPlus)
    }
    val minHeight = when (size) {
        KardoButtonSize.Small -> 36.dp
        KardoButtonSize.Medium -> 44.dp
    }

    val tactileModifier = Modifier
        .tactilePressEffect(
            translationXProvider = { pressTranslation },
            shadowOffsetProvider = { shadowOffset },
            shape = shape,
            shadowColor = colors.shadow
        )
        .then(
            if (variant == KardoButtonVariant.Dashed) {
                Modifier
                    .background(containerColor, shape)
                    .dashedBorder(
                        width = borderWidth.default,
                        color = borderColor,
                        shape = shape
                    )
            } else {
                Modifier.tactileBorderedSurface(
                    containerColor = containerColor,
                    borderColor = borderColor,
                    borderWidth = borderWidth.default,
                    shape = shape
                )
            }
        )
        .defaultMinSize(minHeight = minHeight)

    val buttonColors = ButtonDefaults.buttonColors(
        containerColor = Color.Transparent,
        contentColor = contentColor,
        disabledContainerColor = Color.Transparent,
        disabledContentColor = colors.textMuted
    )

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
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
            if (variant == KardoButtonVariant.Dashed) {
                OutlinedButton(
                    onClick = onClick,
                    modifier = tactileModifier,
                    enabled = enabled,
                    shape = shape,
                    colors = buttonColors,
                    border = null,
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 0.dp,
                        disabledElevation = 0.dp,
                        hoveredElevation = 0.dp,
                        focusedElevation = 0.dp
                    ),
                    contentPadding = contentPadding,
                    interactionSource = interactionSource
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                        content = content
                    )
                }
            } else {
                Button(
                    onClick = onClick,
                    modifier = tactileModifier,
                    enabled = enabled,
                    shape = shape,
                    colors = buttonColors,
                    border = null,
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 0.dp,
                        disabledElevation = 0.dp,
                        hoveredElevation = 0.dp,
                        focusedElevation = 0.dp
                    ),
                    contentPadding = contentPadding,
                    interactionSource = interactionSource
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                        content = content
                    )
                }
            }
        }
    }
}

/**
 * Tactile Neo-Pop Floating Action Button (`54dp`, `16dp` radius, `4dp -> 2dp` hard shadow).
 */
@Composable
fun KardoFloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = stringResource(R.string.cd_add),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() }
) {
    val colors = KardoTheme.colors
    val shapes = KardoTheme.shapes
    val borderWidth = KardoTheme.borderWidth
    val elevation = KardoTheme.elevation
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressTranslation by animateDpAsState(
        targetValue = if (isPressed) elevation.control else elevation.none,
        animationSpec = tween(durationMillis = TACTILE_PRESS_DURATION_MS, easing = FastOutSlowInEasing),
        label = "kardo_fab_translation"
    )
    val shadowOffset by animateDpAsState(
        targetValue = if (isPressed) elevation.control else elevation.card,
        animationSpec = tween(durationMillis = TACTILE_PRESS_DURATION_MS, easing = FastOutSlowInEasing),
        label = "kardo_fab_shadow"
    )

    FloatingActionButton(
        onClick = onClick,
        modifier = modifier
            .size(54.dp)
            .tactilePressEffect(
                translationXProvider = { pressTranslation },
                shadowOffsetProvider = { shadowOffset },
                shape = shapes.lg,
                shadowColor = colors.shadow
            )
            .tactileBorderedSurface(
                containerColor = colors.accentPrimary,
                borderColor = colors.border,
                borderWidth = borderWidth.default,
                shape = shapes.lg
            ),
        shape = shapes.lg,
        containerColor = Color.Transparent,
        contentColor = colors.textOnCandy,
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            focusedElevation = 0.dp,
            hoveredElevation = 0.dp
        ),
        interactionSource = interactionSource
    ) {
        Icon(
            painter = KardoIcons.Add,
            contentDescription = contentDescription,
            tint = colors.textOnCandy,
            modifier = Modifier.size(26.dp)
        )
    }
}

@Composable
private fun ButtonPreviewText(text: String) {
    Text(
        text = text,
        style = KardoTheme.typography.button,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Preview(name = "Primary Light", showBackground = true)
@Composable
private fun KardoButtonPrimaryLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoButton(
                onClick = {},
                variant = KardoButtonVariant.Primary,
                modifier = Modifier.padding(12.dp)
            ) { ButtonPreviewText("儲存卡片") }
        }
    }
}

@Preview(name = "Primary Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun KardoButtonPrimaryDarkPreview() {
    KardoTheme(darkTheme = true) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoButton(
                onClick = {},
                variant = KardoButtonVariant.Primary,
                modifier = Modifier.padding(12.dp)
            ) { ButtonPreviewText("儲存卡片") }
        }
    }
}

@Preview(name = "Secondary Light", showBackground = true)
@Composable
private fun KardoButtonSecondaryLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoButton(
                onClick = {},
                variant = KardoButtonVariant.Secondary,
                modifier = Modifier.padding(12.dp)
            ) { ButtonPreviewText("預覽空狀態") }
        }
    }
}

@Preview(name = "Secondary Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun KardoButtonSecondaryDarkPreview() {
    KardoTheme(darkTheme = true) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoButton(
                onClick = {},
                variant = KardoButtonVariant.Secondary,
                modifier = Modifier.padding(12.dp)
            ) { ButtonPreviewText("預覽空狀態") }
        }
    }
}

@Preview(name = "Success Light", showBackground = true)
@Composable
private fun KardoButtonSuccessLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoButton(
                onClick = {},
                variant = KardoButtonVariant.Success,
                modifier = Modifier.padding(12.dp)
            ) { ButtonPreviewText("確認同步") }
        }
    }
}

@Preview(name = "Danger Light", showBackground = true)
@Composable
private fun KardoButtonDangerLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoButton(
                onClick = {},
                variant = KardoButtonVariant.Danger,
                modifier = Modifier.padding(12.dp)
            ) { ButtonPreviewText("刪除") }
        }
    }
}

@Preview(name = "Info Light", showBackground = true)
@Composable
private fun KardoButtonInfoLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoButton(
                onClick = {},
                variant = KardoButtonVariant.Info,
                modifier = Modifier.padding(12.dp)
            ) { ButtonPreviewText("說明") }
        }
    }
}

@Preview(name = "Preview Variant Light", showBackground = true)
@Composable
private fun KardoButtonPreviewVariantLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoButton(
                onClick = {},
                variant = KardoButtonVariant.Preview,
                modifier = Modifier.padding(12.dp)
            ) { ButtonPreviewText("即時預覽") }
        }
    }
}

@Preview(name = "Dashed Light", showBackground = true)
@Composable
private fun KardoButtonDashedLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoButton(
                onClick = {},
                variant = KardoButtonVariant.Dashed,
                modifier = Modifier.padding(12.dp)
            ) { ButtonPreviewText("新增槽位") }
        }
    }
}

@Preview(name = "Dashed Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun KardoButtonDashedDarkPreview() {
    KardoTheme(darkTheme = true) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoButton(
                onClick = {},
                variant = KardoButtonVariant.Dashed,
                modifier = Modifier.padding(12.dp)
            ) { ButtonPreviewText("新增槽位") }
        }
    }
}

@Preview(name = "Small Size Light", showBackground = true)
@Composable
private fun KardoButtonSmallLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoButton(
                onClick = {},
                variant = KardoButtonVariant.Primary,
                size = KardoButtonSize.Small,
                modifier = Modifier.padding(12.dp)
            ) { ButtonPreviewText("小按鈕") }
        }
    }
}

@Preview(name = "Disabled Light", showBackground = true)
@Composable
private fun KardoButtonDisabledLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoButton(
                onClick = {},
                enabled = false,
                modifier = Modifier.padding(12.dp)
            ) { ButtonPreviewText("已停用") }
        }
    }
}

@Preview(name = "Disabled Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun KardoButtonDisabledDarkPreview() {
    KardoTheme(darkTheme = true) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoButton(
                onClick = {},
                enabled = false,
                modifier = Modifier.padding(12.dp)
            ) { ButtonPreviewText("已停用") }
        }
    }
}

@Preview(name = "FAB Light", showBackground = true)
@Composable
private fun KardoFabLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoFloatingActionButton(
                onClick = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Preview(name = "FAB Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun KardoFabDarkPreview() {
    KardoTheme(darkTheme = true) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoFloatingActionButton(
                onClick = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
