package com.lihan.kardo.feature.barcode.data.mapper

import com.lihan.kardo.core.database.entity.BarcodeEntity
import com.lihan.kardo.feature.barcode.domain.model.BarcodeIconKey
import com.lihan.kardo.feature.barcode.domain.model.BarcodeItem
import com.lihan.kardo.feature.barcode.domain.model.BarcodeToneKey

fun BarcodeEntity.toDomain(): BarcodeItem {
    return BarcodeItem(
        id = id,
        title = title,
        code = code,
        icon = BarcodeIconKey.entries.firstOrNull { it.name == iconKey } ?: BarcodeIconKey.INVOICE,
        tone = BarcodeToneKey.entries.firstOrNull { it.name == toneKey } ?: BarcodeToneKey.YELLOW,
        isSelectedForWidget = isSelectedForWidget,
        createdAtEpochMillis = createdAtEpochMillis
    )
}

fun BarcodeItem.toEntity(): BarcodeEntity {
    return BarcodeEntity(
        id = id,
        title = title,
        code = code,
        iconKey = icon.name,
        toneKey = tone.name,
        isSelectedForWidget = isSelectedForWidget,
        createdAtEpochMillis = createdAtEpochMillis
    )
}
