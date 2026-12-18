package com.lihan.kardo.core.designsystem.component

import android.content.res.Configuration
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lihan.kardo.core.designsystem.R
import com.lihan.kardo.core.designsystem.icon.KardoCardIcon
import com.lihan.kardo.core.designsystem.icon.KardoIcons
import com.lihan.kardo.core.designsystem.modifier.dashedBorder
import com.lihan.kardo.core.designsystem.modifier.tactileBorderedSurface
import com.lihan.kardo.core.designsystem.modifier.tactilePressEffect
import com.lihan.kardo.core.designsystem.theme.KardoCardTone
import com.lihan.kardo.core.designsystem.theme.KardoTheme

enum class KardoSlotSize {
    Standard,
    Compact
}

/**
 * Tactile Neo-Pop rounded-square keytag slot (`56dp` Standard with mini-tag,
 * `38dp` Compact without mini-tag). Applies [tone] and elevates by (-1dp, -1dp)
 * with 3dp hard shadow when [isSelected] is true.
 */
@Composable
fun KardoKeytagSlot(
    icon: KardoCardIcon,
    tone: KardoCardTone,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    slotSize: KardoSlotSize = KardoSlotSize.Standard,
    showLabel: Boolean = (slotSize == KardoSlotSize.Standard),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() }
) {
    val colors = KardoTheme.colors
    val shapes = KardoTheme.shapes
    val typography = KardoTheme.typography
    val borderWidth = KardoTheme.borderWidth
    val elevation = KardoTheme.elevation

    val isPressed by interactionSource.collectIsPressedAsState()

    val slotDimension = when (slotSize) {
        KardoSlotSize.Standard -> 56.dp
        KardoSlotSize.Compact -> 38.dp
    }
    val shape = when (slotSize) {
        KardoSlotSize.Standard -> shapes.squircle
        KardoSlotSize.Compact -> shapes.compactSlot
    }
    val iconSize = when (slotSize) {
        KardoSlotSize.Standard -> 24.dp
        KardoSlotSize.Compact -> 17.dp
    }

    val containerColor = if (isSelected) tone.color else colors.surfaceElevated
    val foregroundColor = if (isSelected) colors.textOnCandy else colors.textPrimary

    val targetOffset = when {
        isPressed -> elevation.control
        isSelected -> (-1).dp
        else -> elevation.none
    }
    val targetShadow = when {
        isPressed -> elevation.none
        isSelected -> elevation.hover
        else -> elevation.control
    }

    val translation by animateDpAsState(
        targetValue = targetOffset,
        animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing),
        label = "kardo_slot_translation"
    )
    val shadowOffset by animateDpAsState(
        targetValue = targetShadow,
        animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing),
        label = "kardo_slot_shadow"
    )

    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        Surface(
            onClick = onClick,
            modifier = modifier
                .size(slotDimension)
                .semantics {
                    role = Role.RadioButton
                    selected = isSelected
                }
                .tactilePressEffect(
                    translationXProvider = { translation },
                    shadowOffsetProvider = { shadowOffset },
                    shape = shape,
                    shadowColor = colors.shadow
                )
                .tactileBorderedSurface(
                    containerColor = containerColor,
                    borderColor = colors.border,
                    borderWidth = borderWidth.default,
                    shape = shape
                ),
            shape = shape,
            color = Color.Transparent,
            contentColor = foregroundColor,
            interactionSource = interactionSource
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 3.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    painter = painterResource(icon.drawableRes),
                    contentDescription = label,
                    tint = foregroundColor,
                    modifier = Modifier.size(iconSize)
                )
                if (showLabel) {
                    Text(
                        text = label,
                        style = typography.slotMiniTag,
                        color = foregroundColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Dashed add slot (`+`) for jumping to the barcode list or adding a new card.
 */
@Composable
fun KardoAddSlot(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    slotSize: KardoSlotSize = KardoSlotSize.Standard,
    contentDescription: String = stringResource(R.string.cd_add_slot),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() }
) {
    val colors = KardoTheme.colors
    val shapes = KardoTheme.shapes
    val borderWidth = KardoTheme.borderWidth
    val elevation = KardoTheme.elevation

    val isPressed by interactionSource.collectIsPressedAsState()
    val slotDimension = when (slotSize) {
        KardoSlotSize.Standard -> 56.dp
        KardoSlotSize.Compact -> 38.dp
    }
    val shape = when (slotSize) {
        KardoSlotSize.Standard -> shapes.squircle
        KardoSlotSize.Compact -> shapes.compactSlot
    }
    val iconSize = when (slotSize) {
        KardoSlotSize.Standard -> 22.dp
        KardoSlotSize.Compact -> 18.dp
    }

    val translation by animateDpAsState(
        targetValue = if (isPressed) elevation.control else elevation.none,
        animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing),
        label = "kardo_add_slot_translation"
    )

    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        Surface(
            onClick = onClick,
            modifier = modifier
                .size(slotDimension)
                .tactilePressEffect(
                    translationXProvider = { translation },
                    shadowOffsetProvider = { elevation.none },
                    shape = shape,
                    shadowColor = colors.shadow
                )
                .dashedBorder(
                    width = borderWidth.default,
                    color = colors.border,
                    shape = shape
                ),
            shape = shape,
            color = colors.surfaceMuted,
            contentColor = colors.textPrimary,
            interactionSource = interactionSource
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    painter = KardoIcons.Add,
                    contentDescription = contentDescription,
                    tint = colors.textPrimary,
                    modifier = Modifier.size(iconSize)
                )
            }
        }
    }
}

@Preview(name = "Standard Unselected Light", showBackground = true)
@Composable
private fun KardoKeytagSlotUnselectedLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoKeytagSlot(
                icon = KardoCardIcon.SevenEleven,
                tone = KardoCardTone.Yellow,
                label = "7-11",
                isSelected = false,
                onClick = {},
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Preview(name = "Standard Selected Light", showBackground = true)
@Composable
private fun KardoKeytagSlotSelectedLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoKeytagSlot(
                icon = KardoCardIcon.Invoice,
                tone = KardoCardTone.Coral,
                label = "載具",
                isSelected = true,
                onClick = {},
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Preview(name = "Standard Selected Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun KardoKeytagSlotSelectedDarkPreview() {
    KardoTheme(darkTheme = true) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoKeytagSlot(
                icon = KardoCardIcon.Invoice,
                tone = KardoCardTone.Coral,
                label = "載具",
                isSelected = true,
                onClick = {},
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Preview(name = "Standard Unselected Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun KardoKeytagSlotUnselectedDarkPreview() {
    KardoTheme(darkTheme = true) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoKeytagSlot(
                icon = KardoCardIcon.FamilyMart,
                tone = KardoCardTone.Mint,
                label = "全家",
                isSelected = false,
                onClick = {},
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Preview(name = "Compact Selected Light", showBackground = true)
@Composable
private fun KardoKeytagSlotCompactLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoKeytagSlot(
                icon = KardoCardIcon.PxMart,
                tone = KardoCardTone.Sky,
                label = "全聯",
                isSelected = true,
                slotSize = KardoSlotSize.Compact,
                onClick = {},
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Preview(name = "Add Slot Light", showBackground = true)
@Composable
private fun KardoAddSlotLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoAddSlot(
                onClick = {},
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Preview(name = "Add Slot Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun KardoAddSlotDarkPreview() {
    KardoTheme(darkTheme = true) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoAddSlot(
                onClick = {},
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}
