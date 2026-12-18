package com.lihan.kardo.core.designsystem.theme

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.lihan.kardo.core.designsystem.R

/**
 * Primitive color palette for the Kardo Tactile Neo-Pop Design System.
 */
object KardoPalette {
    val Cream100 = Color(0xFFF6F0DF)
    val Cream50 = Color(0xFFFFFDF7)
    val White = Color(0xFFFFFFFF)
    val Black = Color(0xFF000000)

    val Zinc100 = Color(0xFFF4F4F5)
    val Zinc200 = Color(0xFFE4E4E7)
    val Zinc400 = Color(0xFFA1A1AA)
    val Zinc600 = Color(0xFF52525B)
    val Zinc900 = Color(0xFF18181B)

    // Dark surface & ink primitives
    val DarkPage = Color(0xFF141316)
    val DarkCanvas = Color(0xFF1C1B20)
    val DarkElevated = Color(0xFF27262C)
    val DarkMuted = Color(0xFF323138)
    val DarkDisabled = Color(0xFF2E2D33)
    val DarkTextPrimary = Color(0xFFFAF7F0)
    val DarkTextSecondary = Color(0xFFB4B4BC)
    val DarkTextMuted = Color(0xFF71717A)

    // Candy-pop & card tone colors
    val Yellow400 = Color(0xFFFFD43B)
    val Yellow100 = Color(0xFFFEF9C3)
    val YellowDarkTint = Color(0xFF3B341E)

    val Peach300 = Color(0xFFFDBA74)

    val Coral300 = Color(0xFFFDA4AF)
    val Coral100 = Color(0xFFFFE4E6)
    val CoralDarkTint = Color(0xFF421D24)

    val Pink300 = Color(0xFFF9A8D4)

    val Lilac300 = Color(0xFFD8B4FE)
    val Lilac100 = Color(0xFFF3E8FF)
    val LilacDarkTint = Color(0xFF322147)

    val Sky300 = Color(0xFF93C5FD)
    val Sky100 = Color(0xFFDBEAFE)
    val SkyDarkTint = Color(0xFF1A2F4A)

    val Aqua300 = Color(0xFF67E8F9)

    val Mint300 = Color(0xFF6EE7B7)
    val Mint100 = Color(0xFFD1FAE5)
    val MintDarkTint = Color(0xFF16362A)

    val Lime300 = Color(0xFFBEF264)
    val Cloud200 = Color(0xFFE2E8F0)
}

/**
 * 10-color user-selectable card palette, decoupled from card icon shapes.
 */
enum class KardoCardTone(
    val color: Color,
    @param:StringRes val labelRes: Int
) {
    Yellow(KardoPalette.Yellow400, R.string.card_tone_yellow),
    Peach(KardoPalette.Peach300, R.string.card_tone_peach),
    Coral(KardoPalette.Coral300, R.string.card_tone_coral),
    Pink(KardoPalette.Pink300, R.string.card_tone_pink),
    Lilac(KardoPalette.Lilac300, R.string.card_tone_lilac),
    Sky(KardoPalette.Sky300, R.string.card_tone_sky),
    Aqua(KardoPalette.Aqua300, R.string.card_tone_aqua),
    Mint(KardoPalette.Mint300, R.string.card_tone_mint),
    Lime(KardoPalette.Lime300, R.string.card_tone_lime),
    Cloud(KardoPalette.Cloud200, R.string.card_tone_cloud)
}

/**
 * Semantic color tokens for Kardo's Tactile Neo-Pop Design System.
 */
@Immutable
data class KardoColors(
    val surfacePage: Color,
    val surfaceCanvas: Color,
    val surfaceElevated: Color,
    val surfaceMuted: Color,
    val surfaceDisabled: Color,
    val surfaceFocus: Color,
    val surfaceEditing: Color,
    val surfaceBarcode: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val textOnCandy: Color,
    val textBarcode: Color,
    val border: Color,
    val borderDisabled: Color,
    val shadow: Color,
    val accentPrimary: Color,
    val accentPrimaryTint: Color,
    val accentSuccess: Color,
    val accentSuccessTint: Color,
    val accentInfo: Color,
    val accentInfoTint: Color,
    val accentDanger: Color,
    val accentDangerTint: Color,
    val accentPreview: Color,
    val accentPreviewTint: Color
)

val LightKardoColors = KardoColors(
    surfacePage = KardoPalette.Cream100,
    surfaceCanvas = KardoPalette.Cream50,
    surfaceElevated = KardoPalette.White,
    surfaceMuted = KardoPalette.Zinc100,
    surfaceDisabled = KardoPalette.Zinc200,
    surfaceFocus = KardoPalette.Yellow100,
    surfaceEditing = KardoPalette.Yellow100,
    surfaceBarcode = KardoPalette.White,
    textPrimary = KardoPalette.Zinc900,
    textSecondary = KardoPalette.Zinc600,
    textMuted = KardoPalette.Zinc400,
    textOnCandy = KardoPalette.Zinc900,
    textBarcode = KardoPalette.Zinc900,
    border = KardoPalette.Zinc900,
    borderDisabled = KardoPalette.Zinc400,
    shadow = KardoPalette.Zinc900,
    accentPrimary = KardoPalette.Yellow400,
    accentPrimaryTint = KardoPalette.Yellow100,
    accentSuccess = KardoPalette.Mint300,
    accentSuccessTint = KardoPalette.Mint100,
    accentInfo = KardoPalette.Sky300,
    accentInfoTint = KardoPalette.Sky100,
    accentDanger = KardoPalette.Coral300,
    accentDangerTint = KardoPalette.Coral100,
    accentPreview = KardoPalette.Lilac300,
    accentPreviewTint = KardoPalette.Lilac100
)

val DarkKardoColors = KardoColors(
    surfacePage = KardoPalette.DarkPage,
    surfaceCanvas = KardoPalette.DarkCanvas,
    surfaceElevated = KardoPalette.DarkElevated,
    surfaceMuted = KardoPalette.DarkMuted,
    surfaceDisabled = KardoPalette.DarkDisabled,
    surfaceFocus = KardoPalette.YellowDarkTint,
    surfaceEditing = KardoPalette.YellowDarkTint,
    surfaceBarcode = KardoPalette.White,
    textPrimary = KardoPalette.DarkTextPrimary,
    textSecondary = KardoPalette.DarkTextSecondary,
    textMuted = KardoPalette.DarkTextMuted,
    textOnCandy = KardoPalette.Zinc900,
    textBarcode = KardoPalette.Zinc900,
    border = KardoPalette.DarkTextPrimary,
    borderDisabled = KardoPalette.Zinc600,
    shadow = KardoPalette.Black,
    accentPrimary = KardoPalette.Yellow400,
    accentPrimaryTint = KardoPalette.YellowDarkTint,
    accentSuccess = KardoPalette.Mint300,
    accentSuccessTint = KardoPalette.MintDarkTint,
    accentInfo = KardoPalette.Sky300,
    accentInfoTint = KardoPalette.SkyDarkTint,
    accentDanger = KardoPalette.Coral300,
    accentDangerTint = KardoPalette.CoralDarkTint,
    accentPreview = KardoPalette.Lilac300,
    accentPreviewTint = KardoPalette.LilacDarkTint
)

val LocalKardoColors = staticCompositionLocalOf { LightKardoColors }
