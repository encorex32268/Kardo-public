package com.lihan.kardo.core.designsystem.component

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lihan.kardo.core.designsystem.icon.KardoIcons
import com.lihan.kardo.core.designsystem.modifier.tactileBorderedSurface
import com.lihan.kardo.core.designsystem.modifier.tactileShadow
import com.lihan.kardo.core.designsystem.theme.KardoTheme

/**
 * Pill-shaped sync status chip with 1.5dp border and 1.5dp hard offset shadow.
 */
@Composable
fun KardoSyncChip(
    label: String,
    modifier: Modifier = Modifier,
    containerColor: Color = KardoTheme.colors.accentSuccess,
    showSyncIcon: Boolean = false
) {
    val colors = KardoTheme.colors
    val shapes = KardoTheme.shapes
    val borderWidth = KardoTheme.borderWidth
    val elevation = KardoTheme.elevation
    val typography = KardoTheme.typography
    val spacing = KardoTheme.spacing

    Surface(
        modifier = modifier
            .tactileShadow(
                offset = elevation.chip,
                shape = shapes.pill,
                color = colors.shadow
            )
            .tactileBorderedSurface(
                containerColor = containerColor,
                borderColor = colors.border,
                borderWidth = borderWidth.thin,
                shape = shapes.pill
            ),
        shape = shapes.pill,
        color = Color.Transparent,
        contentColor = colors.textOnCandy
    ) {
        Row(
            modifier = Modifier.padding(horizontal = spacing.mdPlus, vertical = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showSyncIcon) {
                Icon(
                    painter = KardoIcons.Sync,
                    contentDescription = null,
                    tint = colors.textOnCandy,
                    modifier = Modifier.size(12.dp)
                )
            }
            Text(
                text = label,
                style = typography.listSub,
                color = colors.textOnCandy,
                maxLines = 1
            )
        }
    }
}

/**
 * Compact pill badge displaying auto-detected barcode type (`Space Mono` `10sp`).
 */
@Composable
fun KardoAutoDetectBadge(
    label: String,
    modifier: Modifier = Modifier
) {
    val colors = KardoTheme.colors
    val shapes = KardoTheme.shapes
    val borderWidth = KardoTheme.borderWidth
    val typography = KardoTheme.typography

    Surface(
        modifier = modifier.tactileBorderedSurface(
            containerColor = colors.surfaceCanvas,
            borderColor = colors.border,
            borderWidth = borderWidth.thin,
            shape = shapes.pill
        ),
        shape = shapes.pill,
        color = Color.Transparent,
        contentColor = colors.textPrimary
    ) {
        Text(
            text = label,
            style = typography.badge,
            color = colors.textPrimary,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

@Preview(name = "SyncChip Light", showBackground = true)
@Composable
private fun KardoSyncChipLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoSyncChip(
                label = "同步中",
                showSyncIcon = true,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Preview(name = "SyncChip Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun KardoSyncChipDarkPreview() {
    KardoTheme(darkTheme = true) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoSyncChip(
                label = "已選 4 張",
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Preview(name = "AutoDetectBadge Light", showBackground = true)
@Composable
private fun KardoAutoDetectBadgeLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoAutoDetectBadge(
                label = "載具 · Code 39",
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Preview(name = "AutoDetectBadge Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun KardoAutoDetectBadgeDarkPreview() {
    KardoTheme(darkTheme = true) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoAutoDetectBadge(
                label = "條碼 · Code 128",
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}
