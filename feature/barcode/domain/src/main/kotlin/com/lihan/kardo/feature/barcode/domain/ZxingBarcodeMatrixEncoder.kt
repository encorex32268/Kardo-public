package com.lihan.kardo.feature.barcode.domain

import com.google.zxing.EncodeHintType
import com.google.zxing.oned.Code128Writer
import com.google.zxing.oned.Code39Writer
import com.lihan.kardo.core.domain.Result
import com.lihan.kardo.feature.barcode.domain.model.BarcodeFormat
import com.lihan.kardo.feature.barcode.domain.model.BarcodeValidationError
import com.google.zxing.BarcodeFormat as ZxingBarcodeFormat

class ZxingBarcodeMatrixEncoder : BarcodeMatrixEncoder {

    private val code39Writer = Code39Writer()
    private val code128Writer = Code128Writer()

    override fun encode(
        code: String,
        format: BarcodeFormat
    ): Result<BooleanArray, BarcodeValidationError> {
        val validationError = BarcodeValidator.validateCode(code)
        if (validationError != null) {
            return Result.Error(validationError)
        }

        val normalized = BarcodeTypeDetector.normalizeCode(code)
        return runCatching {
            val hints = mapOf(EncodeHintType.MARGIN to 0)
            val matrix = when (format) {
                BarcodeFormat.CODE_39 -> code39Writer.encode(
                    normalized,
                    ZxingBarcodeFormat.CODE_39,
                    0,
                    1,
                    hints
                )

                BarcodeFormat.CODE_128 -> code128Writer.encode(
                    normalized,
                    ZxingBarcodeFormat.CODE_128,
                    0,
                    1,
                    hints
                )
            }
            BooleanArray(matrix.width) { x -> matrix.get(x, 0) }
        }.fold(
            onSuccess = { Result.Success(it) },
            onFailure = { Result.Error(BarcodeValidationError.ENCODING_FAILED) }
        )
    }
}
