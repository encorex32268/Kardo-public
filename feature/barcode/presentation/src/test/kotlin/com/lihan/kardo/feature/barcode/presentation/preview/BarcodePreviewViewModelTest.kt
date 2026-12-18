package com.lihan.kardo.feature.barcode.presentation.preview

import androidx.lifecycle.SavedStateHandle
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNotEmpty
import assertk.assertions.isTrue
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
class BarcodePreviewViewModelTest {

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
    fun `loads carrier and member barcodes and encodes modules`() = runTest {
        val repository = FakeBarcodeRepository(
            listOf(
                BarcodeItem(
                    id = "carrier-1",
                    title = "手機條碼",
                    code = "/7K9P2M8",
                    icon = BarcodeIconKey.INVOICE,
                    tone = BarcodeToneKey.CORAL,
                    isSelectedForWidget = true,
                    createdAtEpochMillis = 100L
                ),
                BarcodeItem(
                    id = "member-1",
                    title = "7-ELEVEN",
                    code = "OP98210473",
                    icon = BarcodeIconKey.SEVEN_ELEVEN,
                    tone = BarcodeToneKey.YELLOW,
                    isSelectedForWidget = false,
                    createdAtEpochMillis = 200L
                )
            )
        )

        val carrierVm = BarcodePreviewViewModel(
            savedStateHandle = SavedStateHandle(mapOf(BarcodePreviewViewModel.KEY_BARCODE_ID to "carrier-1")),
            barcodeRepository = repository,
            barcodeMatrixEncoder = ZxingBarcodeMatrixEncoder()
        )
        assertThat(carrierVm.state.value.isLoading).isFalse()
        assertThat(carrierVm.state.value.isNotFound).isFalse()
        assertThat(carrierVm.state.value.title).isEqualTo("手機條碼")
        assertThat(carrierVm.state.value.code).isEqualTo("/7K9P2M8")
        assertThat(carrierVm.state.value.barcodeModules.toList()).isNotEmpty()

        val memberVm = BarcodePreviewViewModel(
            savedStateHandle = SavedStateHandle(mapOf(BarcodePreviewViewModel.KEY_BARCODE_ID to "member-1")),
            barcodeRepository = repository,
            barcodeMatrixEncoder = ZxingBarcodeMatrixEncoder()
        )
        assertThat(memberVm.state.value.isLoading).isFalse()
        assertThat(memberVm.state.value.isNotFound).isFalse()
        assertThat(memberVm.state.value.title).isEqualTo("7-ELEVEN")
        assertThat(memberVm.state.value.code).isEqualTo("OP98210473")
        assertThat(memberVm.state.value.barcodeModules.toList()).isNotEmpty()
    }

    @Test
    fun `missing or blank barcodeId sets isNotFound true`() = runTest {
        val repository = FakeBarcodeRepository()

        val missingVm = BarcodePreviewViewModel(
            savedStateHandle = SavedStateHandle(mapOf(BarcodePreviewViewModel.KEY_BARCODE_ID to "does-not-exist")),
            barcodeRepository = repository,
            barcodeMatrixEncoder = ZxingBarcodeMatrixEncoder()
        )
        assertThat(missingVm.state.value.isLoading).isFalse()
        assertThat(missingVm.state.value.isNotFound).isTrue()

        val blankVm = BarcodePreviewViewModel(
            savedStateHandle = SavedStateHandle(mapOf(BarcodePreviewViewModel.KEY_BARCODE_ID to "  ")),
            barcodeRepository = repository,
            barcodeMatrixEncoder = ZxingBarcodeMatrixEncoder()
        )
        assertThat(blankVm.state.value.isLoading).isFalse()
        assertThat(blankVm.state.value.isNotFound).isTrue()
    }

    @Test
    fun `back click emits NavigateBack event`() = runTest {
        val viewModel = BarcodePreviewViewModel(
            savedStateHandle = SavedStateHandle(mapOf(BarcodePreviewViewModel.KEY_BARCODE_ID to "1")),
            barcodeRepository = FakeBarcodeRepository(),
            barcodeMatrixEncoder = ZxingBarcodeMatrixEncoder()
        )

        viewModel.onAction(BarcodePreviewAction.OnBackClick)
        assertThat(viewModel.events.first()).isEqualTo(BarcodePreviewEvent.NavigateBack)
    }
}
