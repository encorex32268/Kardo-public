package com.lihan.kardo.feature.barcode.domain

interface WidgetSyncNotifier {
    suspend fun notifyWidgetDataChanged()
}
