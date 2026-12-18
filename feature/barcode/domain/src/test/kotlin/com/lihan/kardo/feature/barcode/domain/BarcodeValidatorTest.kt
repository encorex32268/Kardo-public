package com.lihan.kardo.feature.barcode.domain

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.lihan.kardo.feature.barcode.domain.model.BarcodeValidationError
import kotlin.test.Test

class BarcodeValidatorTest {

    @Test
    fun `blank or whitespace-only title returns EMPTY_TITLE`() {
        assertThat(BarcodeValidator.validateTitle("")).isEqualTo(BarcodeValidationError.EMPTY_TITLE)
        assertThat(BarcodeValidator.validateTitle("   \t\n ")).isEqualTo(BarcodeValidationError.EMPTY_TITLE)
        assertThat(BarcodeValidator.validateTitle("手機條碼")).isNull()
    }

    @Test
    fun `blank or whitespace-only code returns EMPTY_CODE`() {
        assertThat(BarcodeValidator.validateCode("")).isEqualTo(BarcodeValidationError.EMPTY_CODE)
        assertThat(BarcodeValidator.validateCode("   ")).isEqualTo(BarcodeValidationError.EMPTY_CODE)
    }

    @Test
    fun `relaxed Code 39 allows lowercase and non-8-char carrier codes with valid symbols`() {
        assertThat(BarcodeValidator.validateCode("/7K9P2M8")).isNull()
        assertThat(BarcodeValidator.validateCode("/ab12-.+$%")).isNull()
        assertThat(BarcodeValidator.validateCode("/123")).isNull()
    }

    @Test
    fun `Code 39 rejects unsupported symbols, CJK, and emoji`() {
        assertThat(BarcodeValidator.validateCode("/7K9P2M8!")).isEqualTo(BarcodeValidationError.INVALID_CODE39_CHAR)
        assertThat(BarcodeValidator.validateCode("/發票")).isEqualTo(BarcodeValidationError.INVALID_CODE39_CHAR)
        assertThat(BarcodeValidator.validateCode("/ABC😀")).isEqualTo(BarcodeValidationError.INVALID_CODE39_CHAR)
    }

    @Test
    fun `Code 128 allows printable ASCII and rejects CJK, emoji, and control chars`() {
        assertThat(BarcodeValidator.validateCode("OP98210473")).isNull()
        assertThat(BarcodeValidator.validateCode("PX-8839_2014!")).isNull()
        assertThat(BarcodeValidator.validateCode("會員123")).isEqualTo(BarcodeValidationError.INVALID_CODE128_CHAR)
        assertThat(BarcodeValidator.validateCode("OP😀123")).isEqualTo(BarcodeValidationError.INVALID_CODE128_CHAR)
        assertThat(BarcodeValidator.validateCode("OP\u0007123")).isEqualTo(BarcodeValidationError.INVALID_CODE128_CHAR)
    }
}
