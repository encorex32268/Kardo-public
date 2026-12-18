package com.lihan.kardo.core.designsystem.theme

import kotlin.test.Test
import kotlin.test.assertEquals

class KardoColorsTest {

    @Test
    fun `scan-first barcode colors stay pure white background and dark ink in both modes`() {
        listOf(LightKardoColors, DarkKardoColors).forEach { colors ->
            assertEquals(KardoPalette.White, colors.surfaceBarcode)
            assertEquals(KardoPalette.Zinc900, colors.textBarcode)
        }
    }

    @Test
    fun `candy surface foreground ink stays dark ink in both modes`() {
        listOf(LightKardoColors, DarkKardoColors).forEach { colors ->
            assertEquals(KardoPalette.Zinc900, colors.textOnCandy)
        }
    }

    @Test
    fun `card tones have 10 unique colors matching specification`() {
        val tones = KardoCardTone.entries
        assertEquals(10, tones.size)
        assertEquals(10, tones.map { it.color }.toSet().size)
        assertEquals(KardoPalette.Yellow400, KardoCardTone.Yellow.color)
        assertEquals(KardoPalette.Peach300, KardoCardTone.Peach.color)
        assertEquals(KardoPalette.Coral300, KardoCardTone.Coral.color)
        assertEquals(KardoPalette.Pink300, KardoCardTone.Pink.color)
        assertEquals(KardoPalette.Lilac300, KardoCardTone.Lilac.color)
        assertEquals(KardoPalette.Sky300, KardoCardTone.Sky.color)
        assertEquals(KardoPalette.Aqua300, KardoCardTone.Aqua.color)
        assertEquals(KardoPalette.Mint300, KardoCardTone.Mint.color)
        assertEquals(KardoPalette.Lime300, KardoCardTone.Lime.color)
        assertEquals(KardoPalette.Cloud200, KardoCardTone.Cloud.color)
    }

    @Test
    fun `light and dark palettes match expected surface and border tokens`() {
        assertEquals(KardoPalette.Cream100, LightKardoColors.surfacePage)
        assertEquals(KardoPalette.Cream50, LightKardoColors.surfaceCanvas)
        assertEquals(KardoPalette.Zinc900, LightKardoColors.border)
        assertEquals(KardoPalette.Zinc900, LightKardoColors.shadow)

        assertEquals(KardoPalette.DarkPage, DarkKardoColors.surfacePage)
        assertEquals(KardoPalette.DarkCanvas, DarkKardoColors.surfaceCanvas)
        assertEquals(KardoPalette.DarkTextPrimary, DarkKardoColors.border)
        assertEquals(KardoPalette.Black, DarkKardoColors.shadow)
    }
}
