package com.lihan.kardo.feature.barcode.domain

import com.lihan.kardo.feature.barcode.domain.model.BarcodeItem

object BarcodeSorter {
    private val comparator = compareByDescending<BarcodeItem> { it.isCarrier }
        .thenBy { it.createdAtEpochMillis }
        .thenBy { it.id }

    fun sort(items: List<BarcodeItem>): List<BarcodeItem> {
        return items.sortedWith(comparator)
    }
}
