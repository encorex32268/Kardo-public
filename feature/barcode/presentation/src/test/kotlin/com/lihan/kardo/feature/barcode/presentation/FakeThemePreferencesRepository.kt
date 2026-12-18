package com.lihan.kardo.feature.barcode.presentation

import com.lihan.kardo.core.domain.ThemeMode
import com.lihan.kardo.core.domain.ThemePreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeThemePreferencesRepository(
    initialMode: ThemeMode = ThemeMode.SYSTEM
) : ThemePreferencesRepository {

    private val modeFlow = MutableStateFlow(initialMode)

    override fun observeThemeMode(): Flow<ThemeMode> = modeFlow.asStateFlow()

    override suspend fun setThemeMode(mode: ThemeMode) {
        modeFlow.value = mode
    }
}
