package com.lihan.kardo.feature.barcode.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.lihan.kardo.feature.barcode.domain.HomePreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

class DataStoreHomePreferencesRepository(
    private val dataStore: DataStore<Preferences>
) : HomePreferencesRepository {

    private val previewNoteDismissedKey = booleanPreferencesKey("home_preview_note_dismissed")

    override fun observeIsPreviewNoteDismissed(): Flow<Boolean> {
        return dataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }
            .map { prefs -> prefs[previewNoteDismissedKey] ?: false }
    }

    override suspend fun dismissPreviewNote() {
        dataStore.edit { prefs ->
            prefs[previewNoteDismissedKey] = true
        }
    }
}
