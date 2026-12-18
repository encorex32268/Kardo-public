package com.lihan.kardo.feature.widget

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isLessThanOrEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import kotlin.test.Test

class WidgetBitmapUtilsTest {

    @Test
    fun `calculateMemoryCapBytes guards non-positive dimensions and avoids int overflow`() {
        assertThat(WidgetBitmapUtils.calculateMemoryCapBytes(0, 1920)).isEqualTo(0L)
        assertThat(WidgetBitmapUtils.calculateMemoryCapBytes(1080, -1)).isEqualTo(0L)
        assertThat(WidgetBitmapUtils.calculateMemoryCapBytes(1440, 3120))
            .isEqualTo(6L * 1440L * 3120L)
        assertThat(WidgetBitmapUtils.calculateMemoryCapBytes(50_000, 50_000))
            .isEqualTo(6L * 50_000L * 50_000L)
    }

    @Test
    fun `calculateBarcodeBitmapSpec returns null for invalid inputs or impossible cap`() {
        assertThat(
            WidgetBitmapUtils.calculateBarcodeBitmapSpec(
                moduleCount = 0,
                targetWidthPx = 640,
                targetHeightPx = 144,
                maxMemoryCapBytes = 1_000_000L
            )
        ).isNull()

        assertThat(
            WidgetBitmapUtils.calculateBarcodeBitmapSpec(
                moduleCount = 95,
                targetWidthPx = 0,
                targetHeightPx = 144,
                maxMemoryCapBytes = 1_000_000L
            )
        ).isNull()

        assertThat(
            WidgetBitmapUtils.calculateBarcodeBitmapSpec(
                moduleCount = 95,
                targetWidthPx = 640,
                targetHeightPx = 144,
                maxMemoryCapBytes = 1L
            )
        ).isNull()
    }

    @Test
    fun `calculateBarcodeBitmapSpec aligns width to module count when target is larger`() {
        val spec = WidgetBitmapUtils.calculateBarcodeBitmapSpec(
            moduleCount = 100,
            targetWidthPx = 650,
            targetHeightPx = 140,
            maxMemoryCapBytes = 10_000_000L
        )

        assertThat(spec).isNotNull()
        assertThat(spec!!.widthPx).isEqualTo(600)
        assertThat(spec.heightPx).isEqualTo(140)
        assertThat(spec.estimatedBytes).isEqualTo(600L * 140L * 2L)
    }

    @Test
    fun `calculateBarcodeBitmapSpec downscales within tight per-image memory cap`() {
        val maxCap = 60_000L
        val distinctImages = 3
        val perImageCap = maxCap / distinctImages

        val spec = WidgetBitmapUtils.calculateBarcodeBitmapSpec(
            moduleCount = 95,
            targetWidthPx = 1200,
            targetHeightPx = 300,
            maxMemoryCapBytes = maxCap,
            distinctImageCount = distinctImages
        )

        assertThat(spec).isNotNull()
        assertThat(spec!!.estimatedBytes).isLessThanOrEqualTo(perImageCap)
    }

    @Test
    fun `calculateBarcodeRenderWidthDp caps expanded widths and handles invalid inputs`() {
        assertThat(WidgetBitmapUtils.calculateBarcodeRenderWidthDp(0)).isEqualTo(0)
        assertThat(WidgetBitmapUtils.calculateBarcodeRenderWidthDp(95, maxWidthDp = 0)).isEqualTo(0)

        // FamilyMart Code 128 (90 modules * 2.4 = 216.00002 -> ceil = 217dp)
        assertThat(WidgetBitmapUtils.calculateBarcodeRenderWidthDp(90)).isEqualTo(217)

        // Carrier Code 39 (129 modules * 2.4 = 309.6 -> capped at 298dp)
        assertThat(WidgetBitmapUtils.calculateBarcodeRenderWidthDp(129)).isEqualTo(298)

        // OpenPoint Code 128 (156 modules * 2.4 = 374.4 -> capped at 298dp)
        assertThat(WidgetBitmapUtils.calculateBarcodeRenderWidthDp(156)).isEqualTo(298)
        assertThat(WidgetBitmapUtils.calculateBarcodeRenderWidthDp(300)).isEqualTo(298)
    }

    @Test
    fun `calculateBarcodeDisplayWidthDp bounds expanded widgets and fits narrow widgets`() {
        assertThat(WidgetBitmapUtils.calculateBarcodeDisplayWidthDp(0f, 129)).isEqualTo(0f)
        assertThat(WidgetBitmapUtils.calculateBarcodeDisplayWidthDp(-10f, 129)).isEqualTo(0f)
        assertThat(WidgetBitmapUtils.calculateBarcodeDisplayWidthDp(442f, 0)).isEqualTo(298f)
        assertThat(WidgetBitmapUtils.calculateBarcodeDisplayWidthDp(134f, 0)).isEqualTo(134f)

        // Carrier Code 39 (129 modules) across compact, standard, and expanded widths
        assertThat(WidgetBitmapUtils.calculateBarcodeDisplayWidthDp(134f, 129)).isEqualTo(134f)
        assertThat(WidgetBitmapUtils.calculateBarcodeDisplayWidthDp(204f, 129)).isEqualTo(204f)
        assertThat(WidgetBitmapUtils.calculateBarcodeDisplayWidthDp(314f, 129)).isEqualTo(298f)
        assertThat(WidgetBitmapUtils.calculateBarcodeDisplayWidthDp(442f, 129)).isEqualTo(298f)
        assertThat(WidgetBitmapUtils.calculateBarcodeDisplayWidthDp(594f, 129)).isEqualTo(298f)

        // FamilyMart Code 128 (90 modules) & OpenPoint Code 128 (156 modules)
        assertThat(WidgetBitmapUtils.calculateBarcodeDisplayWidthDp(442f, 90)).isEqualTo(90 * 2.4f)
        assertThat(WidgetBitmapUtils.calculateBarcodeDisplayWidthDp(442f, 156)).isEqualTo(298f)
    }
}
