package com.lihan.kardo.feature.barcode.domain

import com.lihan.kardo.feature.barcode.domain.model.BarcodeFormat
import com.lihan.kardo.feature.barcode.domain.model.BarcodeValidationError

object BarcodeValidator {
    private val code39AllowedChars = setOf(
        '0', '1', '2', '3', '4', '5', '6', '7', '8', '9',
        'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J',
        'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T',
        'U', 'V', 'W', 'X', 'Y', 'Z',
        '-', '.', ' ', '$', '/', '+', '%'
    )

    fun validateTitle(title: String): BarcodeValidationError? {
        return if (title.trim().isEmpty()) BarcodeValidationError.EMPTY_TITLE else null
    }

    fun validateCode(rawCode: String): BarcodeValidationError? {
        val trimmed = rawCode.trim()
        if (trimmed.isEmpty()) {
            return BarcodeValidationError.EMPTY_CODE
        }

        return when (BarcodeTypeDetector.detectFormat(trimmed)) {
            BarcodeFormat.CODE_39 -> {
                val upper = trimmed.uppercase()
                if (upper.any { it !in code39AllowedChars }) {
                    BarcodeValidationError.INVALID_CODE39_CHAR
                } else {
                    null
                }
            }

            BarcodeFormat.CODE_128 -> {
                if (trimmed.any { it.code !in 0x20..0x7E }) {
                    BarcodeValidationError.INVALID_CODE128_CHAR
                } else {
                    null
                }
            }
        }
    }
}
