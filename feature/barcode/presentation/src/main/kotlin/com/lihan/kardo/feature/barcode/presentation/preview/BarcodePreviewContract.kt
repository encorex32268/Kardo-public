package com.lihan.kardo.feature.barcode.presentation.preview

import androidx.compose.runtime.Immutable
import com.lihan.kardo.core.designsystem.icon.KardoCardIcon
import com.lihan.kardo.core.designsystem.theme.KardoCardTone

@Immutable
data class BarcodePreviewState(
    val title: String = "",
    val code: String = "",
    val icon: KardoCardIcon = KardoCardIcon.Invoice,
    val tone: KardoCardTone = KardoCardTone.Yellow,
    val barcodeModules: BooleanArray = BooleanArray(0),
    val isLoading: Boolean = true,
    val isNotFound: Boolean = false
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is BarcodePreviewState) return false
        if (title != other.title) return false
        if (code != other.code) return false
        if (icon != other.icon) return false
        if (tone != other.tone) return false
        if (!barcodeModules.contentEquals(other.barcodeModules)) return false
        if (isLoading != other.isLoading) return false
        if (isNotFound != other.isNotFound) return false
        return true
    }

    override fun hashCode(): Int {
        var result = title.hashCode()
        result = 31 * result + code.hashCode()
        result = 31 * result + icon.hashCode()
        result = 31 * result + tone.hashCode()
        result = 31 * result + barcodeModules.contentHashCode()
        result = 31 * result + isLoading.hashCode()
        result = 31 * result + isNotFound.hashCode()
        return result
    }
}

sealed interface BarcodePreviewAction {
    data object OnBackClick : BarcodePreviewAction
}

sealed interface BarcodePreviewEvent {
    data object NavigateBack : BarcodePreviewEvent
}
