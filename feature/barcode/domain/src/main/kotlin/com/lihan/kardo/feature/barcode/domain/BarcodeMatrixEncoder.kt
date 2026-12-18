package com.lihan.kardo.feature.barcode.domain

import com.lihan.kardo.core.domain.Result
import com.lihan.kardo.feature.barcode.domain.model.BarcodeFormat
import com.lihan.kardo.feature.barcode.domain.model.BarcodeValidationError

interface BarcodeMatrixEncoder {
    fun encode(code: String, format: BarcodeFormat): Result<BooleanArray, BarcodeValidationError>
}
