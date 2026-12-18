package com.lihan.kardo.core.database.di

import androidx.room.Room
import com.lihan.kardo.core.database.KardoDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val coreDatabaseModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            KardoDatabase::class.java,
            "kardo.db"
        ).build()
    }
    single { get<KardoDatabase>().barcodeDao() }
}
