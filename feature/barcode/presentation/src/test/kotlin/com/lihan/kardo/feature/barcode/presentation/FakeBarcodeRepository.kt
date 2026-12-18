package com.lihan.kardo.feature.barcode.presentation

import com.lihan.kardo.core.domain.DataError
import com.lihan.kardo.core.domain.EmptyResult
import com.lihan.kardo.core.domain.Result
import com.lihan.kardo.feature.barcode.domain.BarcodeRepository
import com.lihan.kardo.feature.barcode.domain.BarcodeSorter
import com.lihan.kardo.feature.barcode.domain.model.BarcodeItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeBarcodeRepository(
    initialItems: List<BarcodeItem> = emptyList()
) : BarcodeRepository {
    private val itemsFlow = MutableStateFlow(initialItems)

    val currentItems: List<BarcodeItem>
        get() = itemsFlow.value

    override fun observeAllBarcodes(): Flow<List<BarcodeItem>> {
        return itemsFlow.map { BarcodeSorter.sort(it) }
    }

    override fun observeSelectedBarcodes(): Flow<List<BarcodeItem>> {
        return itemsFlow.map { list ->
            BarcodeSorter.sort(list.filter { it.isSelectedForWidget })
        }
    }

    override suspend fun getBarcodeById(id: String): Result<BarcodeItem, DataError.Local> {
        val found = itemsFlow.value.firstOrNull { it.id == id }
        return if (found != null) Result.Success(found) else Result.Error(DataError.Local.NOT_FOUND)
    }

    override suspend fun upsertBarcode(item: BarcodeItem): EmptyResult<DataError.Local> {
        itemsFlow.value = itemsFlow.value.filterNot { it.id == item.id } + item
        return Result.Success(Unit)
    }

    override suspend fun deleteBarcode(id: String): EmptyResult<DataError.Local> {
        itemsFlow.value = itemsFlow.value.filterNot { it.id == id }
        return Result.Success(Unit)
    }

    override suspend fun setSelectedForWidget(
        id: String,
        isSelected: Boolean
    ): EmptyResult<DataError.Local> {
        itemsFlow.value = itemsFlow.value.map { item ->
            if (item.id == id) item.copy(isSelectedForWidget = isSelected) else item
        }
        return Result.Success(Unit)
    }
}
