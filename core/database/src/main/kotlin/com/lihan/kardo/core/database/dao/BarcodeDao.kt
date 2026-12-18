package com.lihan.kardo.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.lihan.kardo.core.database.entity.BarcodeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BarcodeDao {
    @Query("SELECT * FROM barcodes ORDER BY createdAtEpochMillis ASC")
    fun observeAll(): Flow<List<BarcodeEntity>>

    @Query("SELECT * FROM barcodes WHERE isSelectedForWidget = 1 ORDER BY createdAtEpochMillis ASC")
    fun observeSelected(): Flow<List<BarcodeEntity>>

    @Query("SELECT * FROM barcodes WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): BarcodeEntity?

    @Upsert
    suspend fun upsert(entity: BarcodeEntity)

    @Query("DELETE FROM barcodes WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("UPDATE barcodes SET isSelectedForWidget = :isSelected WHERE id = :id")
    suspend fun updateSelectedForWidget(id: String, isSelected: Boolean)
}
