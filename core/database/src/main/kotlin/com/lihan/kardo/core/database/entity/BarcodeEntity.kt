package com.lihan.kardo.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "barcodes")
data class BarcodeEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val code: String,
    val iconKey: String,
    val toneKey: String,
    val isSelectedForWidget: Boolean,
    val createdAtEpochMillis: Long
)
