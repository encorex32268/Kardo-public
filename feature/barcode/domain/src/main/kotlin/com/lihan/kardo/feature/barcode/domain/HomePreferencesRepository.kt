package com.lihan.kardo.feature.barcode.domain

import kotlinx.coroutines.flow.Flow

interface HomePreferencesRepository {
    fun observeIsPreviewNoteDismissed(): Flow<Boolean>
    suspend fun dismissPreviewNote()
}
