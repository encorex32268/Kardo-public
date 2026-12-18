package com.lihan.kardo.feature.barcode.presentation.mapper

import com.lihan.kardo.core.designsystem.icon.KardoCardIcon
import com.lihan.kardo.core.designsystem.theme.KardoCardTone
import com.lihan.kardo.core.presentation.UiText
import com.lihan.kardo.feature.barcode.domain.model.BarcodeIconKey
import com.lihan.kardo.feature.barcode.domain.model.BarcodeToneKey
import com.lihan.kardo.feature.barcode.domain.model.BarcodeValidationError
import com.lihan.kardo.feature.barcode.presentation.R

fun BarcodeIconKey.toCardIcon(): KardoCardIcon = when (this) {
    BarcodeIconKey.INVOICE -> KardoCardIcon.Invoice
    BarcodeIconKey.SEVEN_ELEVEN -> KardoCardIcon.SevenEleven
    BarcodeIconKey.FAMILY_MART -> KardoCardIcon.FamilyMart
    BarcodeIconKey.PX_MART -> KardoCardIcon.PxMart
    BarcodeIconKey.COFFEE -> KardoCardIcon.Coffee
    BarcodeIconKey.FUEL -> KardoCardIcon.Fuel
    BarcodeIconKey.SHOPPING_BAG -> KardoCardIcon.ShoppingBag
    BarcodeIconKey.SUPERMARKET -> KardoCardIcon.Supermarket
    BarcodeIconKey.STORE -> KardoCardIcon.Store
    BarcodeIconKey.TAG -> KardoCardIcon.Tag
    BarcodeIconKey.UTENSILS -> KardoCardIcon.Utensils
    BarcodeIconKey.CUP_SODA -> KardoCardIcon.CupSoda
    BarcodeIconKey.CAKE -> KardoCardIcon.Cake
    BarcodeIconKey.CAR -> KardoCardIcon.Car
    BarcodeIconKey.TRAIN -> KardoCardIcon.Train
    BarcodeIconKey.BIKE -> KardoCardIcon.Bike
    BarcodeIconKey.PILL -> KardoCardIcon.Pill
    BarcodeIconKey.HEART -> KardoCardIcon.Heart
    BarcodeIconKey.DUMBBELL -> KardoCardIcon.Dumbbell
    BarcodeIconKey.PAW_PRINT -> KardoCardIcon.PawPrint
    BarcodeIconKey.FILM -> KardoCardIcon.Film
    BarcodeIconKey.BOOK_OPEN -> KardoCardIcon.BookOpen
    BarcodeIconKey.GAMEPAD -> KardoCardIcon.Gamepad
    BarcodeIconKey.GIFT -> KardoCardIcon.Gift
}

fun KardoCardIcon.toDomainKey(): BarcodeIconKey = when (this) {
    KardoCardIcon.Invoice -> BarcodeIconKey.INVOICE
    KardoCardIcon.SevenEleven -> BarcodeIconKey.SEVEN_ELEVEN
    KardoCardIcon.FamilyMart -> BarcodeIconKey.FAMILY_MART
    KardoCardIcon.PxMart -> BarcodeIconKey.PX_MART
    KardoCardIcon.Coffee -> BarcodeIconKey.COFFEE
    KardoCardIcon.Fuel -> BarcodeIconKey.FUEL
    KardoCardIcon.ShoppingBag -> BarcodeIconKey.SHOPPING_BAG
    KardoCardIcon.Supermarket -> BarcodeIconKey.SUPERMARKET
    KardoCardIcon.Store -> BarcodeIconKey.STORE
    KardoCardIcon.Tag -> BarcodeIconKey.TAG
    KardoCardIcon.Utensils -> BarcodeIconKey.UTENSILS
    KardoCardIcon.CupSoda -> BarcodeIconKey.CUP_SODA
    KardoCardIcon.Cake -> BarcodeIconKey.CAKE
    KardoCardIcon.Car -> BarcodeIconKey.CAR
    KardoCardIcon.Train -> BarcodeIconKey.TRAIN
    KardoCardIcon.Bike -> BarcodeIconKey.BIKE
    KardoCardIcon.Pill -> BarcodeIconKey.PILL
    KardoCardIcon.Heart -> BarcodeIconKey.HEART
    KardoCardIcon.Dumbbell -> BarcodeIconKey.DUMBBELL
    KardoCardIcon.PawPrint -> BarcodeIconKey.PAW_PRINT
    KardoCardIcon.Film -> BarcodeIconKey.FILM
    KardoCardIcon.BookOpen -> BarcodeIconKey.BOOK_OPEN
    KardoCardIcon.Gamepad -> BarcodeIconKey.GAMEPAD
    KardoCardIcon.Gift -> BarcodeIconKey.GIFT
}

fun BarcodeToneKey.toCardTone(): KardoCardTone = when (this) {
    BarcodeToneKey.YELLOW -> KardoCardTone.Yellow
    BarcodeToneKey.PEACH -> KardoCardTone.Peach
    BarcodeToneKey.CORAL -> KardoCardTone.Coral
    BarcodeToneKey.PINK -> KardoCardTone.Pink
    BarcodeToneKey.LILAC -> KardoCardTone.Lilac
    BarcodeToneKey.SKY -> KardoCardTone.Sky
    BarcodeToneKey.AQUA -> KardoCardTone.Aqua
    BarcodeToneKey.MINT -> KardoCardTone.Mint
    BarcodeToneKey.LIME -> KardoCardTone.Lime
    BarcodeToneKey.CLOUD -> KardoCardTone.Cloud
}

fun KardoCardTone.toDomainKey(): BarcodeToneKey = when (this) {
    KardoCardTone.Yellow -> BarcodeToneKey.YELLOW
    KardoCardTone.Peach -> BarcodeToneKey.PEACH
    KardoCardTone.Coral -> BarcodeToneKey.CORAL
    KardoCardTone.Pink -> BarcodeToneKey.PINK
    KardoCardTone.Lilac -> BarcodeToneKey.LILAC
    KardoCardTone.Sky -> BarcodeToneKey.SKY
    KardoCardTone.Aqua -> BarcodeToneKey.AQUA
    KardoCardTone.Mint -> BarcodeToneKey.MINT
    KardoCardTone.Lime -> BarcodeToneKey.LIME
    KardoCardTone.Cloud -> BarcodeToneKey.CLOUD
}

fun BarcodeValidationError.toUiText(): UiText = when (this) {
    BarcodeValidationError.EMPTY_TITLE -> UiText.StringResource(R.string.error_empty_title)
    BarcodeValidationError.EMPTY_CODE -> UiText.StringResource(R.string.error_empty_code)
    BarcodeValidationError.INVALID_CODE39_CHAR -> UiText.StringResource(R.string.error_invalid_code39)
    BarcodeValidationError.INVALID_CODE128_CHAR -> UiText.StringResource(R.string.error_invalid_code128)
    BarcodeValidationError.ENCODING_FAILED -> UiText.StringResource(R.string.error_encoding_failed)
}
