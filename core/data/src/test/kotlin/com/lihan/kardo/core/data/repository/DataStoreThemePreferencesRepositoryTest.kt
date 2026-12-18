package com.lihan.kardo.core.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.preferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import assertk.assertThat
import assertk.assertions.isEqualTo
import com.lihan.kardo.core.domain.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import java.io.IOException
import kotlin.test.Test

private class FakePreferencesDataStore(
    initial: Preferences = emptyPreferences(),
    private val throwIoOnRead: Boolean = false
) : DataStore<Preferences> {

    private val state = MutableStateFlow(initial)

    override val data: Flow<Preferences> = if (throwIoOnRead) {
        flow { throw IOException("Simulated read error") }
    } else {
        state
    }

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
        val updated = transform(state.value)
        state.value = updated
        return updated
    }
}

class DataStoreThemePreferencesRepositoryTest {

    @Test
    fun `default theme mode is SYSTEM when nothing stored`() = runTest {
        val repository = DataStoreThemePreferencesRepository(FakePreferencesDataStore())
        assertThat(repository.observeThemeMode().first()).isEqualTo(ThemeMode.SYSTEM)
    }

    @Test
    fun `setThemeMode persists DARK and LIGHT values`() = runTest {
        val repository = DataStoreThemePreferencesRepository(FakePreferencesDataStore())

        repository.setThemeMode(ThemeMode.DARK)
        assertThat(repository.observeThemeMode().first()).isEqualTo(ThemeMode.DARK)

        repository.setThemeMode(ThemeMode.LIGHT)
        assertThat(repository.observeThemeMode().first()).isEqualTo(ThemeMode.LIGHT)
    }

    @Test
    fun `unknown stored string falls back to SYSTEM`() = runTest {
        val dataStore = FakePreferencesDataStore(
            initial = preferencesOf(stringPreferencesKey("theme_mode") to "INVALID_VALUE")
        )
        val repository = DataStoreThemePreferencesRepository(dataStore)
        assertThat(repository.observeThemeMode().first()).isEqualTo(ThemeMode.SYSTEM)
    }

    @Test
    fun `IOException on read falls back to SYSTEM`() = runTest {
        val repository = DataStoreThemePreferencesRepository(
            FakePreferencesDataStore(throwIoOnRead = true)
        )
        assertThat(repository.observeThemeMode().first()).isEqualTo(ThemeMode.SYSTEM)
    }
}
