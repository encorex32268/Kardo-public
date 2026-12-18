package com.lihan.kardo.feature.barcode.domain.model

import com.lihan.kardo.core.domain.Error
import com.lihan.kardo.feature.barcode.domain.BarcodeTypeDetector

enum class BarcodeFormat {
    CODE_39,
    CODE_128
}

enum class BarcodeIconKey {
    INVOICE,
    SEVEN_ELEVEN,
    FAMILY_MART,
    PX_MART,
    COFFEE,
    FUEL,
    SHOPPING_BAG,
    SUPERMARKET,
    STORE,
    TAG,
    UTENSILS,
    CUP_SODA,
    CAKE,
    CAR,
    TRAIN,
    BIKE,
    PILL,
    HEART,
    DUMBBELL,
    PAW_PRINT,
    FILM,
    BOOK_OPEN,
    GAMEPAD,
    GIFT
}

enum class BarcodeToneKey {
    YELLOW,
    PEACH,
    CORAL,
    PINK,
    LILAC,
    SKY,
    AQUA,
    MINT,
    LIME,
    CLOUD
}

enum class BarcodeValidationError : Error {
    EMPTY_TITLE,
    EMPTY_CODE,
    INVALID_CODE39_CHAR,
    INVALID_CODE128_CHAR,
    ENCODING_FAILED
}

data class BarcodeItem(
    val id: String,
    val title: String,
    val code: String,
    val icon: BarcodeIconKey,
    val tone: BarcodeToneKey,
    val isSelectedForWidget: Boolean,
    val createdAtEpochMillis: Long
) {
    val isCarrier: Boolean
        get() = BarcodeTypeDetector.isCarrier(code)

    val format: BarcodeFormat
        get() = BarcodeTypeDetector.detectFormat(code)
}
