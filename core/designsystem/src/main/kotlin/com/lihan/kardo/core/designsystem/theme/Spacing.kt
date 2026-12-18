package com.lihan.kardo.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Spacing scale tokens for Kardo's Tactile Neo-Pop Design System.
 */
@Immutable
data class KardoSpacing(
    val xxs: Dp = 2.dp,
    val xs: Dp = 4.dp,
    val sm: Dp = 6.dp,
    val md: Dp = 8.dp,
    val mdPlus: Dp = 10.dp,
    val lg: Dp = 12.dp,
    val lgPlus: Dp = 14.dp,
    val xl: Dp = 16.dp,
    val xxl: Dp = 20.dp,
    val xxxl: Dp = 24.dp,
    val huge: Dp = 32.dp
)

val DefaultKardoSpacing = KardoSpacing()

val LocalKardoSpacing = staticCompositionLocalOf { DefaultKardoSpacing }
