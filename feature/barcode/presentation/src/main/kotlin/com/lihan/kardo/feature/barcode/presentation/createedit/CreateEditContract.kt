package com.lihan.kardo.feature.barcode.presentation.createedit

import androidx.compose.runtime.Immutable
import com.lihan.kardo.core.designsystem.icon.KardoCardIcon
import com.lihan.kardo.core.designsystem.theme.KardoCardTone
import com.lihan.kardo.core.presentation.UiText

@Immutable
data class CreateEditState(
    val barcodeId: String? = null,
    val title: String = "",
    val code: String = "",
    val selectedIcon: KardoCardIcon = KardoCardIcon.Invoice,
    val selectedTone: KardoCardTone = KardoCardTone.Yellow,
    val isCarrierDetected: Boolean = false,
    val previewModules: BooleanArray = BooleanArray(0),
    val titleError: UiText? = null,
    val codeError: UiText? = null,
    val showDeleteConfirmation: Boolean = false,
    val showIconPickerSheet: Boolean = false,
    val isSaving: Boolean = false,
    val isLoading: Boolean = false
) {
    val isEditMode: Boolean
        get() = barcodeId != null

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is CreateEditState) return false
        if (barcodeId != other.barcodeId) return false
        if (title != other.title) return false
        if (code != other.code) return false
        if (selectedIcon != other.selectedIcon) return false
        if (selectedTone != other.selectedTone) return false
        if (isCarrierDetected != other.isCarrierDetected) return false
        if (!previewModules.contentEquals(other.previewModules)) return false
        if (titleError != other.titleError) return false
        if (codeError != other.codeError) return false
        if (showDeleteConfirmation != other.showDeleteConfirmation) return false
        if (showIconPickerSheet != other.showIconPickerSheet) return false
        if (isSaving != other.isSaving) return false
        if (isLoading != other.isLoading) return false
        return true
    }

    override fun hashCode(): Int {
        var result = barcodeId?.hashCode() ?: 0
        result = 31 * result + title.hashCode()
        result = 31 * result + code.hashCode()
        result = 31 * result + selectedIcon.hashCode()
        result = 31 * result + selectedTone.hashCode()
        result = 31 * result + isCarrierDetected.hashCode()
        result = 31 * result + previewModules.contentHashCode()
        result = 31 * result + (titleError?.hashCode() ?: 0)
        result = 31 * result + (codeError?.hashCode() ?: 0)
        result = 31 * result + showDeleteConfirmation.hashCode()
        result = 31 * result + showIconPickerSheet.hashCode()
        result = 31 * result + isSaving.hashCode()
        result = 31 * result + isLoading.hashCode()
        return result
    }
}

sealed interface CreateEditAction {
    data class OnTitleChange(val title: String) : CreateEditAction
    data class OnCodeChange(val code: String) : CreateEditAction
    data class OnIconSelect(val icon: KardoCardIcon) : CreateEditAction
    data class OnToneSelect(val tone: KardoCardTone) : CreateEditAction
    data object OnOpenIconPicker : CreateEditAction
    data object OnDismissIconPicker : CreateEditAction
    data object OnSaveClick : CreateEditAction
    data object OnDeleteClick : CreateEditAction
    data object OnConfirmDelete : CreateEditAction
    data object OnDismissDelete : CreateEditAction
    data object OnBackClick : CreateEditAction
}

sealed interface CreateEditEvent {
    data object NavigateBack : CreateEditEvent
}
