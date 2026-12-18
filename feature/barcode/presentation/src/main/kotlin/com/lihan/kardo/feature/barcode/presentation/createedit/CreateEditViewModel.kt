package com.lihan.kardo.feature.barcode.presentation.createedit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lihan.kardo.core.designsystem.icon.KardoCardIcon
import com.lihan.kardo.core.designsystem.theme.KardoCardTone
import com.lihan.kardo.core.domain.Result
import com.lihan.kardo.core.domain.onSuccess
import com.lihan.kardo.feature.barcode.domain.BarcodeMatrixEncoder
import com.lihan.kardo.feature.barcode.domain.BarcodeRepository
import com.lihan.kardo.feature.barcode.domain.BarcodeTypeDetector
import com.lihan.kardo.feature.barcode.domain.BarcodeValidator
import com.lihan.kardo.feature.barcode.domain.model.BarcodeItem
import com.lihan.kardo.feature.barcode.presentation.mapper.toCardIcon
import com.lihan.kardo.feature.barcode.presentation.mapper.toCardTone
import com.lihan.kardo.feature.barcode.presentation.mapper.toDomainKey
import com.lihan.kardo.feature.barcode.presentation.mapper.toUiText
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class CreateEditViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val barcodeRepository: BarcodeRepository,
    private val barcodeMatrixEncoder: BarcodeMatrixEncoder
) : ViewModel() {

    private val barcodeId: String? = savedStateHandle.get<String>(KEY_BARCODE_ID)
    private var existingCreatedAt: Long? = null
    private var existingSelectedForWidget: Boolean = true

    private val _state = MutableStateFlow(
        CreateEditState(
            barcodeId = barcodeId,
            title = savedStateHandle.get<String>(KEY_TITLE).orEmpty(),
            code = savedStateHandle.get<String>(KEY_CODE).orEmpty(),
            selectedIcon = savedStateHandle.get<String>(KEY_ICON)?.let { name ->
                KardoCardIcon.entries.firstOrNull { it.name == name }
            } ?: KardoCardIcon.Invoice,
            selectedTone = savedStateHandle.get<String>(KEY_TONE)?.let { name ->
                KardoCardTone.entries.firstOrNull { it.name == name }
            } ?: KardoCardTone.Yellow,
            isLoading = barcodeId != null && !savedStateHandle.contains(KEY_LOADED)
        )
    )
    val state = _state.asStateFlow()

    private val _events = Channel<CreateEditEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        if (barcodeId != null && !savedStateHandle.contains(KEY_LOADED)) {
            loadExistingBarcode(barcodeId)
        } else {
            refreshPreview(_state.value.code)
        }
    }

    private fun loadExistingBarcode(id: String) {
        viewModelScope.launch {
            barcodeRepository.getBarcodeById(id).onSuccess { item ->
                existingCreatedAt = item.createdAtEpochMillis
                existingSelectedForWidget = item.isSelectedForWidget
                savedStateHandle[KEY_LOADED] = true
                savedStateHandle[KEY_TITLE] = item.title
                savedStateHandle[KEY_CODE] = item.code
                val cardIcon = item.icon.toCardIcon()
                val cardTone = item.tone.toCardTone()
                savedStateHandle[KEY_ICON] = cardIcon.name
                savedStateHandle[KEY_TONE] = cardTone.name

                _state.update {
                    it.copy(
                        title = item.title,
                        code = item.code,
                        selectedIcon = cardIcon,
                        selectedTone = cardTone,
                        isLoading = false
                    )
                }
                refreshPreview(item.code)
            }
            _state.update { it.copy(isLoading = false) }
        }
    }

    fun onAction(action: CreateEditAction) {
        when (action) {
            is CreateEditAction.OnTitleChange -> {
                savedStateHandle[KEY_TITLE] = action.title
                _state.update { it.copy(title = action.title, titleError = null) }
            }

            is CreateEditAction.OnCodeChange -> {
                savedStateHandle[KEY_CODE] = action.code
                _state.update { it.copy(code = action.code, codeError = null) }
                refreshPreview(action.code)
            }

            is CreateEditAction.OnIconSelect -> {
                savedStateHandle[KEY_ICON] = action.icon.name
                _state.update {
                    it.copy(
                        selectedIcon = action.icon,
                        showIconPickerSheet = false
                    )
                }
            }

            CreateEditAction.OnOpenIconPicker -> {
                _state.update { it.copy(showIconPickerSheet = true) }
            }

            CreateEditAction.OnDismissIconPicker -> {
                _state.update { it.copy(showIconPickerSheet = false) }
            }

            is CreateEditAction.OnToneSelect -> {
                savedStateHandle[KEY_TONE] = action.tone.name
                _state.update { it.copy(selectedTone = action.tone) }
            }

            CreateEditAction.OnSaveClick -> saveBarcode()
            CreateEditAction.OnDeleteClick -> {
                if (_state.value.isEditMode) {
                    _state.update { it.copy(showDeleteConfirmation = true) }
                }
            }

            CreateEditAction.OnDismissDelete -> {
                _state.update { it.copy(showDeleteConfirmation = false) }
            }

            CreateEditAction.OnConfirmDelete -> deleteBarcode()
            CreateEditAction.OnBackClick -> {
                viewModelScope.launch {
                    _events.send(CreateEditEvent.NavigateBack)
                }
            }
        }
    }

    private fun refreshPreview(rawCode: String) {
        val codeToEncode = rawCode.trim().ifEmpty { DEFAULT_PREVIEW_CODE }
        val isCarrier = BarcodeTypeDetector.isCarrier(codeToEncode)
        val format = BarcodeTypeDetector.detectFormat(codeToEncode)
        val modules = when (val encoded = barcodeMatrixEncoder.encode(codeToEncode, format)) {
            is Result.Success -> encoded.data
            is Result.Error -> BooleanArray(0)
        }
        _state.update {
            it.copy(
                isCarrierDetected = BarcodeTypeDetector.isCarrier(rawCode),
                previewModules = modules
            )
        }
    }

    private fun saveBarcode() {
        val current = _state.value
        if (current.isSaving) return

        val titleError = BarcodeValidator.validateTitle(current.title)
        val codeError = BarcodeValidator.validateCode(current.code)
        if (titleError != null || codeError != null) {
            _state.update {
                it.copy(
                    titleError = titleError?.toUiText(),
                    codeError = codeError?.toUiText()
                )
            }
            return
        }

        val normalizedCode = BarcodeTypeDetector.normalizeCode(current.code)
        val format = BarcodeTypeDetector.detectFormat(normalizedCode)
        val encodeResult = barcodeMatrixEncoder.encode(normalizedCode, format)
        if (encodeResult is Result.Error) {
            _state.update { it.copy(codeError = encodeResult.error.toUiText()) }
            return
        }

        _state.update { it.copy(isSaving = true) }
        val item = BarcodeItem(
            id = current.barcodeId ?: UUID.randomUUID().toString(),
            title = current.title.trim(),
            code = normalizedCode,
            icon = current.selectedIcon.toDomainKey(),
            tone = current.selectedTone.toDomainKey(),
            isSelectedForWidget = existingSelectedForWidget,
            createdAtEpochMillis = existingCreatedAt ?: System.currentTimeMillis()
        )

        viewModelScope.launch {
            barcodeRepository.upsertBarcode(item)
                .onSuccess {
                    _events.send(CreateEditEvent.NavigateBack)
                }
            _state.update { it.copy(isSaving = false) }
        }
    }

    private fun deleteBarcode() {
        val id = _state.value.barcodeId ?: return
        _state.update { it.copy(showDeleteConfirmation = false, isSaving = true) }
        viewModelScope.launch {
            barcodeRepository.deleteBarcode(id)
                .onSuccess {
                    _events.send(CreateEditEvent.NavigateBack)
                }
            _state.update { it.copy(isSaving = false) }
        }
    }

    private companion object {
        const val KEY_BARCODE_ID = "barcodeId"
        const val KEY_TITLE = "draft_title"
        const val KEY_CODE = "draft_code"
        const val KEY_ICON = "draft_icon"
        const val KEY_TONE = "draft_tone"
        const val KEY_LOADED = "draft_loaded"
        const val DEFAULT_PREVIEW_CODE = "/KARDO01"
    }
}
