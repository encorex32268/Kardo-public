package com.lihan.kardo.core.data.di

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.lihan.kardo.core.data.repository.DataStoreThemePreferencesRepository
import com.lihan.kardo.core.domain.ThemePreferencesRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val coreDataModule = module {
    single<ThemePreferencesRepository> {
        val dataStore = PreferenceDataStoreFactory.create(
            produceFile = { androidContext().filesDir.resolve("kardo_theme_prefs.preferences_pb") }
        )
        DataStoreThemePreferencesRepository(dataStore)
    }
}
