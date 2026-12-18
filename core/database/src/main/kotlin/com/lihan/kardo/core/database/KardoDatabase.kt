package com.lihan.kardo.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.lihan.kardo.core.database.dao.BarcodeDao
import com.lihan.kardo.core.database.entity.BarcodeEntity

@Database(
    entities = [BarcodeEntity::class],
    version = 1,
    exportSchema = true
)
abstract class KardoDatabase : RoomDatabase() {
    abstract fun barcodeDao(): BarcodeDao
}
