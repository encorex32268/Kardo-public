package com.lihan.kardo.core.designsystem.component

import android.content.res.Configuration
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lihan.kardo.core.designsystem.R
import com.lihan.kardo.core.designsystem.icon.KardoIcons
import com.lihan.kardo.core.designsystem.modifier.tactileBorderedSurface
import com.lihan.kardo.core.designsystem.modifier.tactilePressEffect
import com.lihan.kardo.core.designsystem.theme.KardoCardTone
import com.lihan.kardo.core.designsystem.theme.KardoTheme

/**
 * 5 x 2 grid color picker displaying all 10 user-selectable [KardoCardTone] swatches.
 */
@Composable
fun KardoColorPicker(
    selectedTone: KardoCardTone,
    onToneSelected: (KardoCardTone) -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = KardoTheme.spacing
    val rows = KardoCardTone.entries.chunked(5)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.md)
    ) {
        rows.forEach { rowTones ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.md)
            ) {
                rowTones.forEach { tone ->
                    KardoColorSwatch(
                        tone = tone,
                        isSelected = tone == selectedTone,
                        onClick = { onToneSelected(tone) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun KardoColorSwatch(
    tone: KardoCardTone,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KardoTheme.colors
    val shapes = KardoTheme.shapes
    val borderWidth = KardoTheme.borderWidth
    val elevation = KardoTheme.elevation

    val toneName = stringResource(tone.labelRes)
    val swatchDescription = stringResource(R.string.cd_color_swatch, toneName)
    val selectedDescription = stringResource(R.string.cd_color_selected)

    val translation by animateDpAsState(
        targetValue = if (isSelected) (-1).dp else elevation.none,
        animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing),
        label = "kardo_swatch_translation"
    )
    val shadowOffset by animateDpAsState(
        targetValue = if (isSelected) elevation.control else elevation.none,
        animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing),
        label = "kardo_swatch_shadow"
    )

    val resolvedBorderWidth = if (isSelected) borderWidth.default else borderWidth.thin

    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        Surface(
            onClick = onClick,
            modifier = modifier
                .height(32.dp)
                .semantics {
                    role = Role.RadioButton
                    selected = isSelected
                    contentDescription = if (isSelected) {
                        "$swatchDescription, $selectedDescription"
                    } else {
                        swatchDescription
                    }
                }
                .tactilePressEffect(
                    translationXProvider = { translation },
                    shadowOffsetProvider = { shadowOffset },
                    shape = shapes.xs,
                    shadowColor = colors.shadow
                )
                .tactileBorderedSurface(
                    containerColor = tone.color,
                    borderColor = colors.border,
                    borderWidth = resolvedBorderWidth,
                    shape = shapes.xs
                ),
            shape = shapes.xs,
            color = Color.Transparent
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (isSelected) {
                    Icon(
                        painter = KardoIcons.Check,
                        contentDescription = null,
                        tint = colors.textOnCandy,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Preview(name = "ColorPicker Light", showBackground = true)
@Composable
private fun KardoColorPickerLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoColorPicker(
                selectedTone = KardoCardTone.Yellow,
                onToneSelected = {},
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Preview(name = "ColorPicker Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun KardoColorPickerDarkPreview() {
    KardoTheme(darkTheme = true) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoColorPicker(
                selectedTone = KardoCardTone.Coral,
                onToneSelected = {},
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}
