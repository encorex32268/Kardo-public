package com.lihan.kardo.core.designsystem.component

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lihan.kardo.core.designsystem.modifier.tactileBorderedSurface
import com.lihan.kardo.core.designsystem.modifier.tactileShadow
import com.lihan.kardo.core.designsystem.theme.KardoPalette
import com.lihan.kardo.core.designsystem.theme.KardoTheme

enum class KardoCardVariant {
    WidgetContainer,
    BarcodeBox,
    ListItem,
    FormBlock,
    PreviewCard,
    DeckNote
}

/**
 * Tactile Neo-Pop card container with variant-specific surfaces, hard shadows, and borders.
 * [KardoCardVariant.BarcodeBox] always enforces a pure white scan-first surface and dark ink
 * even in dark mode.
 */
@Composable
fun KardoCard(
    modifier: Modifier = Modifier,
    variant: KardoCardVariant = KardoCardVariant.FormBlock,
    isEditing: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = KardoTheme.colors
    val shapes = KardoTheme.shapes
    val borderWidth = KardoTheme.borderWidth
    val elevation = KardoTheme.elevation
    val spacing = KardoTheme.spacing

    val shape = when (variant) {
        KardoCardVariant.WidgetContainer -> shapes.widget
        else -> shapes.lg
    }

    val containerColor = when (variant) {
        KardoCardVariant.WidgetContainer -> colors.surfaceCanvas
        KardoCardVariant.BarcodeBox -> colors.surfaceBarcode
        KardoCardVariant.ListItem -> if (isEditing) colors.surfaceEditing else colors.surfaceElevated
        KardoCardVariant.FormBlock -> colors.surfaceElevated
        KardoCardVariant.PreviewCard -> colors.accentPreview
        KardoCardVariant.DeckNote -> colors.accentPrimary
    }

    val contentColor = when (variant) {
        KardoCardVariant.BarcodeBox -> colors.textBarcode
        KardoCardVariant.PreviewCard, KardoCardVariant.DeckNote -> colors.textOnCandy
        else -> colors.textPrimary
    }

    val borderColor = when (variant) {
        // BarcodeBox keeps a dark ink frame against its pure white background for scan contrast
        KardoCardVariant.BarcodeBox -> KardoPalette.Zinc900
        else -> colors.border
    }

    val shadowOffset = when (variant) {
        KardoCardVariant.WidgetContainer -> elevation.card
        KardoCardVariant.BarcodeBox -> elevation.none
        else -> elevation.control
    }

    val contentPadding = when (variant) {
        KardoCardVariant.WidgetContainer -> PaddingValues(spacing.lg)
        KardoCardVariant.BarcodeBox -> PaddingValues(horizontal = spacing.xl, vertical = spacing.lg)
        KardoCardVariant.ListItem -> PaddingValues(horizontal = spacing.mdPlus, vertical = spacing.mdPlus)
        KardoCardVariant.FormBlock -> PaddingValues(spacing.lg)
        KardoCardVariant.PreviewCard -> PaddingValues(spacing.mdPlus)
        KardoCardVariant.DeckNote -> PaddingValues(horizontal = spacing.lgPlus, vertical = spacing.lg)
    }

    val cardModifier = modifier
        .tactileShadow(
            offset = shadowOffset,
            shape = shape,
            color = colors.shadow
        )
        .tactileBorderedSurface(
            containerColor = containerColor,
            borderColor = borderColor,
            borderWidth = borderWidth.default,
            shape = shape
        )

    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = cardModifier,
            shape = shape,
            color = Color.Transparent,
            contentColor = contentColor
        ) {
            Column(
                modifier = Modifier.padding(contentPadding),
                content = content
            )
        }
    } else {
        Surface(
            modifier = cardModifier,
            shape = shape,
            color = Color.Transparent,
            contentColor = contentColor
        ) {
            Column(
                modifier = Modifier.padding(contentPadding),
                content = content
            )
        }
    }
}

@Preview(name = "WidgetContainer Light", showBackground = true)
@Composable
private fun KardoCardWidgetLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoCard(
                variant = KardoCardVariant.WidgetContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text("桌面小工具容器", style = KardoTheme.typography.sectionTitle)
            }
        }
    }
}

@Preview(name = "BarcodeBox Light", showBackground = true)
@Composable
private fun KardoCardBarcodeLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoCard(
                variant = KardoCardVariant.BarcodeBox,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text("/7K9P2M8", style = KardoTheme.typography.monoTop)
            }
        }
    }
}

@Preview(name = "BarcodeBox Dark (Scan-First White)", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun KardoCardBarcodeDarkPreview() {
    KardoTheme(darkTheme = true) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoCard(
                variant = KardoCardVariant.BarcodeBox,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text("/7K9P2M8", style = KardoTheme.typography.monoTop)
            }
        }
    }
}

@Preview(name = "ListItem Default Light", showBackground = true)
@Composable
private fun KardoCardListItemLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoCard(
                variant = KardoCardVariant.ListItem,
                isEditing = false,
                onClick = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text("7-ELEVEN", style = KardoTheme.typography.listTitle)
            }
        }
    }
}

@Preview(name = "ListItem Editing Light", showBackground = true)
@Composable
private fun KardoCardListItemEditingLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoCard(
                variant = KardoCardVariant.ListItem,
                isEditing = true,
                onClick = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text("編輯中項目", style = KardoTheme.typography.listTitle)
            }
        }
    }
}

@Preview(name = "ListItem Editing Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun KardoCardListItemEditingDarkPreview() {
    KardoTheme(darkTheme = true) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoCard(
                variant = KardoCardVariant.ListItem,
                isEditing = true,
                onClick = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text("編輯中項目", style = KardoTheme.typography.listTitle)
            }
        }
    }
}

@Preview(name = "PreviewCard Light", showBackground = true)
@Composable
private fun KardoCardPreviewLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoCard(
                variant = KardoCardVariant.PreviewCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text("即時預覽卡匣", style = KardoTheme.typography.sectionTitle)
            }
        }
    }
}

@Preview(name = "DeckNote Light", showBackground = true)
@Composable
private fun KardoCardDeckNoteLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoCard(
                variant = KardoCardVariant.DeckNote,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text("提示卡匣筆記", style = KardoTheme.typography.bodyLead)
            }
        }
    }
}
