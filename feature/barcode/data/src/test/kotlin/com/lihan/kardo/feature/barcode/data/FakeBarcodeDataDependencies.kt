package com.lihan.kardo.feature.barcode.data

import com.lihan.kardo.core.database.dao.BarcodeDao
import com.lihan.kardo.core.database.entity.BarcodeEntity
import com.lihan.kardo.feature.barcode.domain.WidgetSyncNotifier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeBarcodeDao : BarcodeDao {
    private val entitiesFlow = MutableStateFlow<List<BarcodeEntity>>(emptyList())
    var shouldThrowOnWrite: Boolean = false
    var shouldThrowOnRead: Boolean = false

    override fun observeAll(): Flow<List<BarcodeEntity>> {
        return entitiesFlow.map { list -> list.sortedBy { it.createdAtEpochMillis } }
    }

    override fun observeSelected(): Flow<List<BarcodeEntity>> {
        return entitiesFlow.map { list ->
            list.filter { it.isSelectedForWidget }.sortedBy { it.createdAtEpochMillis }
        }
    }

    override suspend fun getById(id: String): BarcodeEntity? {
        if (shouldThrowOnRead) throw IllegalStateException("Simulated read error")
        return entitiesFlow.value.firstOrNull { it.id == id }
    }

    override suspend fun upsert(entity: BarcodeEntity) {
        if (shouldThrowOnWrite) throw IllegalStateException("Simulated write error")
        val current = entitiesFlow.value.filterNot { it.id == entity.id }
        entitiesFlow.value = current + entity
    }

    override suspend fun deleteById(id: String) {
        if (shouldThrowOnWrite) throw IllegalStateException("Simulated delete error")
        entitiesFlow.value = entitiesFlow.value.filterNot { it.id == id }
    }

    override suspend fun updateSelectedForWidget(id: String, isSelected: Boolean) {
        if (shouldThrowOnWrite) throw IllegalStateException("Simulated update error")
        entitiesFlow.value = entitiesFlow.value.map { entity ->
            if (entity.id == id) entity.copy(isSelectedForWidget = isSelected) else entity
        }
    }
}

class FakeWidgetSyncNotifier : WidgetSyncNotifier {
    var notifyCount: Int = 0
        private set

    override suspend fun notifyWidgetDataChanged() {
        notifyCount++
    }
}
