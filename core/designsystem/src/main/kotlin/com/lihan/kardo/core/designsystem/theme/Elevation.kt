package com.lihan.kardo.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Border width tokens for Kardo's Tactile Neo-Pop Design System.
 */
@Immutable
data class KardoBorderWidth(
    val thin: Dp = 1.5.dp,
    val default: Dp = 2.dp,
    val heavy: Dp = 3.dp
)

/**
 * Zero-blur hard offset shadow tokens.
 */
@Immutable
data class KardoElevation(
    val none: Dp = 0.dp,
    val chip: Dp = 1.5.dp,
    val control: Dp = 2.dp,
    val hover: Dp = 3.dp,
    val card: Dp = 4.dp
)

val DefaultKardoBorderWidth = KardoBorderWidth()
val DefaultKardoElevation = KardoElevation()

val LocalKardoBorderWidth = staticCompositionLocalOf { DefaultKardoBorderWidth }
val LocalKardoElevation = staticCompositionLocalOf { DefaultKardoElevation }
