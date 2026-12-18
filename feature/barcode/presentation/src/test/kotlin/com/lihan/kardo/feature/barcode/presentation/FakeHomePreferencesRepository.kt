package com.lihan.kardo.feature.barcode.presentation

import com.lihan.kardo.feature.barcode.domain.HomePreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeHomePreferencesRepository(
    initialDismissed: Boolean = false
) : HomePreferencesRepository {

    private val dismissedFlow = MutableStateFlow(initialDismissed)

    override fun observeIsPreviewNoteDismissed(): Flow<Boolean> = dismissedFlow.asStateFlow()

    override suspend fun dismissPreviewNote() {
        dismissedFlow.value = true
    }
}
