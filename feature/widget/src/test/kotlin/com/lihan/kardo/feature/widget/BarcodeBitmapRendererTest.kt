package com.lihan.kardo.feature.widget

import assertk.assertThat
import assertk.assertions.isLessThanOrEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import kotlin.test.Test

class BarcodeBitmapRendererTest {

    @Test
    fun `empty modules or non-positive target returns null spec without allocating bitmap`() {
        val emptySpec = WidgetBitmapUtils.calculateBarcodeBitmapSpec(
            moduleCount = 0,
            targetWidthPx = 320,
            targetHeightPx = 72,
            maxMemoryCapBytes = 5_000_000L
        )
        assertThat(emptySpec).isNull()

        val zeroHeightSpec = WidgetBitmapUtils.calculateBarcodeBitmapSpec(
            moduleCount = 64,
            targetWidthPx = 320,
            targetHeightPx = 0,
            maxMemoryCapBytes = 5_000_000L
        )
        assertThat(zeroHeightSpec).isNull()
    }

    @Test
    fun `very wide module array still respects target width and memory cap`() {
        val spec = WidgetBitmapUtils.calculateBarcodeBitmapSpec(
            moduleCount = 1200,
            targetWidthPx = 960,
            targetHeightPx = 216,
            maxMemoryCapBytes = 100_000L,
            distinctImageCount = 2
        )

        assertThat(spec).isNotNull()
        assertThat(spec!!.widthPx).isLessThanOrEqualTo(960)
        assertThat(spec.estimatedBytes).isLessThanOrEqualTo(50_000L)
    }
}
