package com.lihan.kardo.feature.barcode.presentation.list

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.lihan.kardo.feature.barcode.domain.model.BarcodeIconKey
import com.lihan.kardo.feature.barcode.domain.model.BarcodeItem
import com.lihan.kardo.feature.barcode.domain.model.BarcodeToneKey
import com.lihan.kardo.feature.barcode.presentation.FakeBarcodeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

@OptIn(ExperimentalCoroutinesApi::class)
class KardoListViewModelTest {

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
    fun `toggling selection updates repository and selectedCount`() = runTest {
        val repository = FakeBarcodeRepository(
            listOf(
                BarcodeItem(
                    id = "1",
                    title = "手機條碼",
                    code = "/7K9P2M8",
                    icon = BarcodeIconKey.INVOICE,
                    tone = BarcodeToneKey.CORAL,
                    isSelectedForWidget = true,
                    createdAtEpochMillis = 100L
                ),
                BarcodeItem(
                    id = "2",
                    title = "7-11",
                    code = "OP98210473",
                    icon = BarcodeIconKey.SEVEN_ELEVEN,
                    tone = BarcodeToneKey.YELLOW,
                    isSelectedForWidget = false,
                    createdAtEpochMillis = 200L
                )
            )
        )
        val viewModel = KardoListViewModel(repository)
        backgroundScope.launch(testDispatcher) { viewModel.state.collect {} }

        assertThat(viewModel.state.value.selectedCount).isEqualTo(1)

        viewModel.onAction(KardoListAction.OnToggleSelected(id = "2", isSelected = true))
        assertThat(viewModel.state.value.selectedCount).isEqualTo(2)
    }

    @Test
    fun `navigation actions emit expected events`() = runTest {
        val viewModel = KardoListViewModel(FakeBarcodeRepository())

        viewModel.onAction(KardoListAction.OnAddClick)
        assertThat(viewModel.events.first()).isEqualTo(KardoListEvent.NavigateToCreate)

        viewModel.onAction(KardoListAction.OnItemClick("42"))
        assertThat(viewModel.events.first()).isEqualTo(KardoListEvent.NavigateToEdit("42"))

        viewModel.onAction(KardoListAction.OnBackClick)
        assertThat(viewModel.events.first()).isEqualTo(KardoListEvent.NavigateBack)
    }
}
