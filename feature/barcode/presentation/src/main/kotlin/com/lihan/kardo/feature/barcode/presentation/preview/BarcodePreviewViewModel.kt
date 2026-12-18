package com.lihan.kardo.feature.barcode.presentation.preview

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lihan.kardo.core.domain.Result
import com.lihan.kardo.feature.barcode.domain.BarcodeMatrixEncoder
import com.lihan.kardo.feature.barcode.domain.BarcodeRepository
import com.lihan.kardo.feature.barcode.domain.BarcodeTypeDetector
import com.lihan.kardo.feature.barcode.presentation.mapper.toCardIcon
import com.lihan.kardo.feature.barcode.presentation.mapper.toCardTone
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BarcodePreviewViewModel(
    savedStateHandle: SavedStateHandle,
    private val barcodeRepository: BarcodeRepository,
    private val barcodeMatrixEncoder: BarcodeMatrixEncoder
) : ViewModel() {

    private val barcodeId: String? = savedStateHandle.get<String>(KEY_BARCODE_ID)

    private val _state = MutableStateFlow(BarcodePreviewState())
    val state = _state.asStateFlow()

    private val _events = Channel<BarcodePreviewEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        loadBarcode(barcodeId)
    }

    private fun loadBarcode(id: String?) {
        if (id.isNullOrBlank()) {
            _state.update { it.copy(isLoading = false, isNotFound = true) }
            return
        }

        viewModelScope.launch {
            when (val result = barcodeRepository.getBarcodeById(id)) {
                is Result.Success -> {
                    val item = result.data
                    val format = BarcodeTypeDetector.detectFormat(item.code)
                    val modules = when (val encoded = barcodeMatrixEncoder.encode(item.code, format)) {
                        is Result.Success -> encoded.data
                        is Result.Error -> BooleanArray(0)
                    }
                    _state.update {
                        it.copy(
                            title = item.title,
                            code = item.code,
                            icon = item.icon.toCardIcon(),
                            tone = item.tone.toCardTone(),
                            barcodeModules = modules,
                            isLoading = false,
                            isNotFound = false
                        )
                    }
                }

                is Result.Error -> {
                    _state.update { it.copy(isLoading = false, isNotFound = true) }
                }
            }
        }
    }

    fun onAction(action: BarcodePreviewAction) {
        when (action) {
            BarcodePreviewAction.OnBackClick -> {
                viewModelScope.launch {
                    _events.send(BarcodePreviewEvent.NavigateBack)
                }
            }
        }
    }

    companion object {
        const val KEY_BARCODE_ID = "barcodeId"
    }
}
