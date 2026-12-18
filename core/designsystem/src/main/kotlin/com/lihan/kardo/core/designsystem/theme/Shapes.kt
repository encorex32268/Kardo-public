package com.lihan.kardo.core.designsystem.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * Corner radius tokens for Kardo's Tactile Neo-Pop Design System.
 */
@Immutable
data class KardoShapes(
    val xs: Shape = RoundedCornerShape(8.dp),
    val sm: Shape = RoundedCornerShape(10.dp),
    val compactSlot: Shape = RoundedCornerShape(11.dp),
    val md: Shape = RoundedCornerShape(12.dp),
    val squircle: Shape = RoundedCornerShape(14.dp),
    val lg: Shape = RoundedCornerShape(16.dp),
    val xl: Shape = RoundedCornerShape(20.dp),
    val widget: Shape = RoundedCornerShape(22.dp),
    val pill: Shape = CircleShape
)

val DefaultKardoShapes = KardoShapes()

val LocalKardoShapes = staticCompositionLocalOf { DefaultKardoShapes }
