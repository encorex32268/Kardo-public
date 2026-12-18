package com.lihan.kardo

import android.app.Application
import com.lihan.kardo.core.data.di.coreDataModule
import com.lihan.kardo.core.database.di.coreDatabaseModule
import com.lihan.kardo.feature.barcode.data.di.barcodeDataModule
import com.lihan.kardo.feature.barcode.presentation.di.barcodePresentationModule
import com.lihan.kardo.feature.widget.di.widgetModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class KardoApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@KardoApplication)
            modules(
                coreDataModule,
                coreDatabaseModule,
                barcodeDataModule,
                barcodePresentationModule,
                widgetModule
            )
        }
    }
}
