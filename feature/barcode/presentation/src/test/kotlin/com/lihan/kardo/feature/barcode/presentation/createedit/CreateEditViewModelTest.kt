package com.lihan.kardo.feature.barcode.presentation.createedit

import androidx.lifecycle.SavedStateHandle
import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNotEmpty
import assertk.assertions.isNotNull
import assertk.assertions.isTrue
import com.lihan.kardo.core.designsystem.icon.KardoCardIcon
import com.lihan.kardo.core.designsystem.theme.KardoCardTone
import com.lihan.kardo.feature.barcode.domain.ZxingBarcodeMatrixEncoder
import com.lihan.kardo.feature.barcode.domain.model.BarcodeIconKey
import com.lihan.kardo.feature.barcode.domain.model.BarcodeItem
import com.lihan.kardo.feature.barcode.domain.model.BarcodeToneKey
import com.lihan.kardo.feature.barcode.presentation.FakeBarcodeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CreateEditViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `invalid input blocks save and sets field errors`() = runTest {
        val repository = FakeBarcodeRepository()
        val viewModel = CreateEditViewModel(
            savedStateHandle = SavedStateHandle(),
            barcodeRepository = repository,
            barcodeMatrixEncoder = ZxingBarcodeMatrixEncoder()
        )

        viewModel.onAction(CreateEditAction.OnTitleChange("   "))
        viewModel.onAction(CreateEditAction.OnCodeChange("/中文"))
        viewModel.onAction(CreateEditAction.OnSaveClick)

        assertThat(viewModel.state.value.titleError).isNotNull()
        assertThat(viewModel.state.value.codeError).isNotNull()
        assertThat(repository.currentItems).isEmpty()
    }

    @Test
    fun `valid carrier input auto-detects carrier, normalizes uppercase, saves, and navigates back`() = runTest {
        val repository = FakeBarcodeRepository()
        val viewModel = CreateEditViewModel(
            savedStateHandle = SavedStateHandle(),
            barcodeRepository = repository,
            barcodeMatrixEncoder = ZxingBarcodeMatrixEncoder()
        )

        viewModel.onAction(CreateEditAction.OnIconSelect(KardoCardIcon.Invoice))
        viewModel.onAction(CreateEditAction.OnToneSelect(KardoCardTone.Coral))
        viewModel.onAction(CreateEditAction.OnTitleChange(" 手機條碼 "))
        viewModel.onAction(CreateEditAction.OnCodeChange(" /7k9p2m8 "))

        assertThat(viewModel.state.value.isCarrierDetected).isTrue()
        assertThat(viewModel.state.value.previewModules.toList()).isNotEmpty()

        viewModel.onAction(CreateEditAction.OnSaveClick)

        assertThat(repository.currentItems.size).isEqualTo(1)
        val saved = repository.currentItems.first()
        assertThat(saved.title).isEqualTo("手機條碼")
        assertThat(saved.code).isEqualTo("/7K9P2M8")
        assertThat(saved.isCarrier).isTrue()
        assertThat(viewModel.events.first()).isEqualTo(CreateEditEvent.NavigateBack)
    }

    @Test
    fun `edit mode loads existing item and delete confirmation removes item`() = runTest {
        val existing = BarcodeItem(
            id = "edit-1",
            title = "7-ELEVEN",
            code = "OP98210473",
            icon = BarcodeIconKey.SEVEN_ELEVEN,
            tone = BarcodeToneKey.YELLOW,
            isSelectedForWidget = true,
            createdAtEpochMillis = 123L
        )
        val repository = FakeBarcodeRepository(listOf(existing))
        val viewModel = CreateEditViewModel(
            savedStateHandle = SavedStateHandle(mapOf("barcodeId" to "edit-1")),
            barcodeRepository = repository,
            barcodeMatrixEncoder = ZxingBarcodeMatrixEncoder()
        )

        assertThat(viewModel.state.value.isEditMode).isTrue()
        assertThat(viewModel.state.value.title).isEqualTo("7-ELEVEN")
        assertThat(viewModel.state.value.isCarrierDetected).isFalse()

        viewModel.onAction(CreateEditAction.OnDeleteClick)
        assertThat(viewModel.state.value.showDeleteConfirmation).isTrue()

        viewModel.onAction(CreateEditAction.OnConfirmDelete)
        assertThat(repository.currentItems).isEmpty()
        assertThat(viewModel.events.first()).isEqualTo(CreateEditEvent.NavigateBack)
    }

    @Test
    fun `icon picker sheet opens, dismisses, and closes automatically on icon selection`() = runTest {
        val viewModel = CreateEditViewModel(
            savedStateHandle = SavedStateHandle(),
            barcodeRepository = FakeBarcodeRepository(),
            barcodeMatrixEncoder = ZxingBarcodeMatrixEncoder()
        )

        assertThat(viewModel.state.value.showIconPickerSheet).isFalse()

        viewModel.onAction(CreateEditAction.OnOpenIconPicker)
        assertThat(viewModel.state.value.showIconPickerSheet).isTrue()

        viewModel.onAction(CreateEditAction.OnDismissIconPicker)
        assertThat(viewModel.state.value.showIconPickerSheet).isFalse()

        viewModel.onAction(CreateEditAction.OnOpenIconPicker)
        assertThat(viewModel.state.value.showIconPickerSheet).isTrue()

        viewModel.onAction(CreateEditAction.OnIconSelect(KardoCardIcon.Dumbbell))
        assertThat(viewModel.state.value.selectedIcon).isEqualTo(KardoCardIcon.Dumbbell)
        assertThat(viewModel.state.value.showIconPickerSheet).isFalse()
    }
}
