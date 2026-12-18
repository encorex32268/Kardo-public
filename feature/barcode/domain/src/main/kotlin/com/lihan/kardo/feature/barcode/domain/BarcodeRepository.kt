package com.lihan.kardo.feature.barcode.domain

import com.lihan.kardo.core.domain.DataError
import com.lihan.kardo.core.domain.EmptyResult
import com.lihan.kardo.core.domain.Result
import com.lihan.kardo.feature.barcode.domain.model.BarcodeItem
import kotlinx.coroutines.flow.Flow

interface BarcodeRepository {
    fun observeAllBarcodes(): Flow<List<BarcodeItem>>
    fun observeSelectedBarcodes(): Flow<List<BarcodeItem>>
    suspend fun getBarcodeById(id: String): Result<BarcodeItem, DataError.Local>
    suspend fun upsertBarcode(item: BarcodeItem): EmptyResult<DataError.Local>
    suspend fun deleteBarcode(id: String): EmptyResult<DataError.Local>
    suspend fun setSelectedForWidget(id: String, isSelected: Boolean): EmptyResult<DataError.Local>
}
