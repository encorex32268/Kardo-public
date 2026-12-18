package com.lihan.kardo.feature.barcode.domain

import com.lihan.kardo.feature.barcode.domain.model.BarcodeFormat

object BarcodeTypeDetector {
    fun isCarrier(rawCode: String): Boolean {
        return rawCode.trim().startsWith('/')
    }

    fun detectFormat(rawCode: String): BarcodeFormat {
        return if (isCarrier(rawCode)) BarcodeFormat.CODE_39 else BarcodeFormat.CODE_128
    }

    fun normalizeCode(rawCode: String): String {
        val trimmed = rawCode.trim()
        return if (isCarrier(trimmed)) trimmed.uppercase() else trimmed
    }
}
