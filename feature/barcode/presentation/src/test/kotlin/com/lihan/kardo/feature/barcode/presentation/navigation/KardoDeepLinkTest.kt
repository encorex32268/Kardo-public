package com.lihan.kardo.feature.barcode.presentation.navigation

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import kotlin.test.Test

class KardoDeepLinkTest {

    @Test
    fun `parses barcode deep link with boostBrightness true`() {
        val result = KardoDeepLink.parse("kardo://barcode/abc-123?boostBrightness=true")

        assertThat(result).isEqualTo(
            KardoDeepLink.Barcode(barcodeId = "abc-123", boostBrightness = true)
        )
    }

    @Test
    fun `parses barcode deep link without boostBrightness defaulting to false`() {
        val result = KardoDeepLink.parse("kardo://barcode/abc-123")

        assertThat(result).isEqualTo(
            KardoDeepLink.Barcode(barcodeId = "abc-123", boostBrightness = false)
        )
    }

    @Test
    fun `decodes url-encoded barcode id`() {
        val result = KardoDeepLink.parse("kardo://barcode/id%20with%20space?boostBrightness=true")

        assertThat(result).isEqualTo(
            KardoDeepLink.Barcode(barcodeId = "id with space", boostBrightness = true)
        )
    }

    @Test
    fun `parses list deep link`() {
        val result = KardoDeepLink.parse("kardo://list")

        assertThat(result).isEqualTo(KardoDeepLink.List)
    }

    @Test
    fun `returns null for invalid scheme, unknown host, missing id, or blank uri`() {
        assertThat(KardoDeepLink.parse("https://barcode/abc-123")).isNull()
        assertThat(KardoDeepLink.parse("kardo://unknown/abc-123")).isNull()
        assertThat(KardoDeepLink.parse("kardo://barcode/")).isNull()
        assertThat(KardoDeepLink.parse("kardo://barcode")).isNull()
        assertThat(KardoDeepLink.parse(null)).isNull()
        assertThat(KardoDeepLink.parse("   ")).isNull()
    }
}
