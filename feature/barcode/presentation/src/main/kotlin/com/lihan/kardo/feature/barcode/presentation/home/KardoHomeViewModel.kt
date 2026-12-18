package com.lihan.kardo.feature.barcode.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lihan.kardo.core.domain.Result
import com.lihan.kardo.core.domain.ThemeMode
import com.lihan.kardo.core.domain.ThemePreferencesRepository
import com.lihan.kardo.feature.barcode.domain.BarcodeMatrixEncoder
import com.lihan.kardo.feature.barcode.domain.BarcodeRepository
import com.lihan.kardo.feature.barcode.domain.BarcodeTypeDetector
import com.lihan.kardo.feature.barcode.domain.HomePreferencesRepository
import com.lihan.kardo.feature.barcode.presentation.mapper.toCardIcon
import com.lihan.kardo.feature.barcode.presentation.mapper.toCardTone
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class KardoHomeViewModel(
    barcodeRepository: BarcodeRepository,
    private val barcodeMatrixEncoder: BarcodeMatrixEncoder,
    private val homePreferencesRepository: HomePreferencesRepository,
    private val themePreferencesRepository: ThemePreferencesRepository
) : ViewModel() {

    private val selectedSlotId = MutableStateFlow<String?>(null)
    private val _events = Channel<KardoHomeEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    val state = combine(
        barcodeRepository.observeSelectedBarcodes(),
        selectedSlotId,
        homePreferencesRepository.observeIsPreviewNoteDismissed(),
        themePreferencesRepository.observeThemeMode()
    ) { items, currentId, isPreviewNoteDismissed, themeMode ->
        val slots = items.map { item ->
            KardoHomeSlotUi(
                id = item.id,
                title = item.title,
                code = item.code,
                icon = item.icon.toCardIcon(),
                tone = item.tone.toCardTone()
            )
        }
        val activeSlot = slots.firstOrNull { it.id == currentId } ?: slots.firstOrNull()
        val modules = if (activeSlot != null) {
            val format = BarcodeTypeDetector.detectFormat(activeSlot.code)
            when (val result = barcodeMatrixEncoder.encode(activeSlot.code, format)) {
                is Result.Success -> result.data
                is Result.Error -> BooleanArray(0)
            }
        } else {
            BooleanArray(0)
        }

        KardoHomeState(
            slots = slots,
            activeSlotId = activeSlot?.id,
            activeBarcodeModules = modules,
            isPreviewNoteDismissed = isPreviewNoteDismissed,
            themeMode = themeMode,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = KardoHomeState()
    )

    fun onAction(action: KardoHomeAction) {
        when (action) {
            is KardoHomeAction.OnSelectSlot -> {
                selectedSlotId.value = action.id
            }

            KardoHomeAction.OnAddSlotClick -> {
                viewModelScope.launch {
                    _events.send(KardoHomeEvent.NavigateToList)
                }
            }

            KardoHomeAction.OnBarcodeClick -> {
                val activeId = state.value.activeSlot?.id ?: return
                viewModelScope.launch {
                    _events.send(KardoHomeEvent.NavigateToPreview(activeId))
                }
            }

            KardoHomeAction.OnDismissPreviewNote -> {
                viewModelScope.launch {
                    homePreferencesRepository.dismissPreviewNote()
                }
            }

            is KardoHomeAction.OnToggleTheme -> {
                val nextMode = if (action.currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK
                viewModelScope.launch {
                    themePreferencesRepository.setThemeMode(nextMode)
                }
            }
        }
    }
}
