package com.lihan.kardo.feature.barcode.presentation.list

import androidx.compose.runtime.Immutable
import com.lihan.kardo.core.designsystem.icon.KardoCardIcon
import com.lihan.kardo.core.designsystem.theme.KardoCardTone

@Immutable
data class KardoListItemUi(
    val id: String,
    val title: String,
    val code: String,
    val icon: KardoCardIcon,
    val tone: KardoCardTone,
    val isSelectedForWidget: Boolean
)

@Immutable
data class KardoListState(
    val items: List<KardoListItemUi> = emptyList(),
    val isLoading: Boolean = true
) {
    val selectedCount: Int
        get() = items.count { it.isSelectedForWidget }
}

sealed interface KardoListAction {
    data class OnToggleSelected(val id: String, val isSelected: Boolean) : KardoListAction
    data class OnItemClick(val id: String) : KardoListAction
    data object OnAddClick : KardoListAction
    data object OnBackClick : KardoListAction
}

sealed interface KardoListEvent {
    data object NavigateBack : KardoListEvent
    data object NavigateToCreate : KardoListEvent
    data class NavigateToEdit(val barcodeId: String) : KardoListEvent
}
