package com.lihan.kardo.feature.barcode.data.repository

import com.lihan.kardo.core.database.dao.BarcodeDao
import com.lihan.kardo.core.domain.DataError
import com.lihan.kardo.core.domain.EmptyResult
import com.lihan.kardo.core.domain.Result
import com.lihan.kardo.feature.barcode.data.mapper.toDomain
import com.lihan.kardo.feature.barcode.data.mapper.toEntity
import com.lihan.kardo.feature.barcode.domain.BarcodeRepository
import com.lihan.kardo.feature.barcode.domain.BarcodeSorter
import com.lihan.kardo.feature.barcode.domain.WidgetSyncNotifier
import com.lihan.kardo.feature.barcode.domain.model.BarcodeItem
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class OfflineFirstBarcodeRepository(
    private val barcodeDao: BarcodeDao,
    private val widgetSyncNotifier: WidgetSyncNotifier
) : BarcodeRepository {

    override fun observeAllBarcodes(): Flow<List<BarcodeItem>> {
        return barcodeDao.observeAll().map { entities ->
            BarcodeSorter.sort(entities.map { it.toDomain() })
        }
    }

    override fun observeSelectedBarcodes(): Flow<List<BarcodeItem>> {
        return barcodeDao.observeSelected().map { entities ->
            BarcodeSorter.sort(entities.map { it.toDomain() })
        }
    }

    override suspend fun getBarcodeById(id: String): Result<BarcodeItem, DataError.Local> {
        return try {
            val entity = barcodeDao.getById(id)
            if (entity != null) {
                Result.Success(entity.toDomain())
            } else {
                Result.Error(DataError.Local.NOT_FOUND)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.Error(DataError.Local.UNKNOWN)
        }
    }

    override suspend fun upsertBarcode(item: BarcodeItem): EmptyResult<DataError.Local> {
        return try {
            barcodeDao.upsert(item.toEntity())
            widgetSyncNotifier.notifyWidgetDataChanged()
            Result.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.Error(DataError.Local.UNKNOWN)
        }
    }

    override suspend fun deleteBarcode(id: String): EmptyResult<DataError.Local> {
        return try {
            barcodeDao.deleteById(id)
            widgetSyncNotifier.notifyWidgetDataChanged()
            Result.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.Error(DataError.Local.UNKNOWN)
        }
    }

    override suspend fun setSelectedForWidget(
        id: String,
        isSelected: Boolean
    ): EmptyResult<DataError.Local> {
        return try {
            barcodeDao.updateSelectedForWidget(id = id, isSelected = isSelected)
            widgetSyncNotifier.notifyWidgetDataChanged()
            Result.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.Error(DataError.Local.UNKNOWN)
        }
    }
}
