package com.lihan.kardo.feature.barcode.domain

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.lihan.kardo.feature.barcode.domain.model.BarcodeFormat
import kotlin.test.Test

class BarcodeTypeDetectorTest {

    @Test
    fun `leading slash after trimming detects carrier and CODE_39`() {
        assertThat(BarcodeTypeDetector.isCarrier("/7K9P2M8")).isTrue()
        assertThat(BarcodeTypeDetector.isCarrier("  /ab12 ")).isTrue()
        assertThat(BarcodeTypeDetector.detectFormat(" /7K9P2M8")).isEqualTo(BarcodeFormat.CODE_39)
    }

    @Test
    fun `non-slash code detects member barcode and CODE_128`() {
        assertThat(BarcodeTypeDetector.isCarrier("OP98210473")).isFalse()
        assertThat(BarcodeTypeDetector.isCarrier("7-11/123")).isFalse()
        assertThat(BarcodeTypeDetector.detectFormat("OP98210473")).isEqualTo(BarcodeFormat.CODE_128)
    }

    @Test
    fun `normalizeCode uppercases carrier only and preserves case for member code`() {
        assertThat(BarcodeTypeDetector.normalizeCode(" /ab12c34 ")).isEqualTo("/AB12C34")
        assertThat(BarcodeTypeDetector.normalizeCode(" Op9821aB ")).isEqualTo("Op9821aB")
    }
}
