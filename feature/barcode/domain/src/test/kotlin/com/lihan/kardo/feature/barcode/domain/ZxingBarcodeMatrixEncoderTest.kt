package com.lihan.kardo.feature.barcode.domain

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThan
import assertk.assertions.isInstanceOf
import assertk.assertions.isTrue
import com.lihan.kardo.core.domain.Result
import com.lihan.kardo.feature.barcode.domain.model.BarcodeFormat
import com.lihan.kardo.feature.barcode.domain.model.BarcodeValidationError
import kotlin.test.Test

class ZxingBarcodeMatrixEncoderTest {

    private val encoder = ZxingBarcodeMatrixEncoder()

    @Test
    fun `encodes lowercase carrier code as uppercase CODE_39 boolean bars`() {
        val result = encoder.encode(" /7k9p2m8 ", BarcodeFormat.CODE_39)
        assertThat(result).isInstanceOf<Result.Success<BooleanArray>>()
        val bars = (result as Result.Success).data
        assertThat(bars.size).isGreaterThan(10)
        assertThat(bars.any { it }).isTrue()
        assertThat(bars.any { !it }).isTrue()
    }

    @Test
    fun `encodes member barcode as CODE_128 boolean bars`() {
        val result = encoder.encode("OP98210473", BarcodeFormat.CODE_128)
        assertThat(result).isInstanceOf<Result.Success<BooleanArray>>()
        val bars = (result as Result.Success).data
        assertThat(bars.size).isGreaterThan(10)
        assertThat(bars.any { it }).isTrue()
    }

    @Test
    fun `returns validation error on blank or invalid characters`() {
        val blankResult = encoder.encode("   ", BarcodeFormat.CODE_128)
        assertThat(blankResult).isEqualTo(Result.Error(BarcodeValidationError.EMPTY_CODE))

        val emojiResult = encoder.encode("OP😀123", BarcodeFormat.CODE_128)
        assertThat(emojiResult).isEqualTo(Result.Error(BarcodeValidationError.INVALID_CODE128_CHAR))
    }
}
