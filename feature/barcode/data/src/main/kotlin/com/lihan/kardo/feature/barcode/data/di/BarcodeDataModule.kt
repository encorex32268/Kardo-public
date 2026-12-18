package com.lihan.kardo.feature.barcode.data.di

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.lihan.kardo.feature.barcode.data.repository.DataStoreHomePreferencesRepository
import com.lihan.kardo.feature.barcode.data.repository.OfflineFirstBarcodeRepository
import com.lihan.kardo.feature.barcode.domain.BarcodeMatrixEncoder
import com.lihan.kardo.feature.barcode.domain.BarcodeRepository
import com.lihan.kardo.feature.barcode.domain.HomePreferencesRepository
import com.lihan.kardo.feature.barcode.domain.ZxingBarcodeMatrixEncoder
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val barcodeDataModule = module {
    singleOf(::OfflineFirstBarcodeRepository) bind BarcodeRepository::class
    singleOf(::ZxingBarcodeMatrixEncoder) bind BarcodeMatrixEncoder::class
    single<HomePreferencesRepository> {
        val dataStore = PreferenceDataStoreFactory.create(
            produceFile = { androidContext().filesDir.resolve("kardo_home_prefs.preferences_pb") }
        )
        DataStoreHomePreferencesRepository(dataStore)
    }
}
