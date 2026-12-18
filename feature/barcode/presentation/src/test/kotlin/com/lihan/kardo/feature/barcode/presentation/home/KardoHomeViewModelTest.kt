package com.lihan.kardo.feature.barcode.presentation.home

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNotEmpty
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.lihan.kardo.core.domain.ThemeMode
import com.lihan.kardo.feature.barcode.domain.ZxingBarcodeMatrixEncoder
import com.lihan.kardo.feature.barcode.domain.model.BarcodeIconKey
import com.lihan.kardo.feature.barcode.domain.model.BarcodeItem
import com.lihan.kardo.feature.barcode.domain.model.BarcodeToneKey
import com.lihan.kardo.feature.barcode.presentation.FakeBarcodeRepository
import com.lihan.kardo.feature.barcode.presentation.FakeHomePreferencesRepository
import com.lihan.kardo.feature.barcode.presentation.FakeThemePreferencesRepository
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
class KardoHomeViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun sampleItem(id: String, code: String, selected: Boolean = true) = BarcodeItem(
        id = id,
        title = id,
        code = code,
        icon = BarcodeIconKey.INVOICE,
        tone = BarcodeToneKey.YELLOW,
        isSelectedForWidget = selected,
        createdAtEpochMillis = 100L
    )

    @Test
    fun `empty selected list yields empty slots and null activeSlot`() = runTest {
        val repository = FakeBarcodeRepository(
            listOf(sampleItem(id = "1", code = "/7K9P2M8", selected = false))
        )
        val viewModel = KardoHomeViewModel(
            repository,
            ZxingBarcodeMatrixEncoder(),
            FakeHomePreferencesRepository(),
            FakeThemePreferencesRepository()
        )
        backgroundScope.launch(testDispatcher) { viewModel.state.collect {} }

        assertThat(viewModel.state.value.slots).isEmpty()
        assertThat(viewModel.state.value.activeSlot).isNull()
    }

    @Test
    fun `selecting slot updates activeSlot and falls back when active slot is unselected`() = runTest {
        val repository = FakeBarcodeRepository(
            listOf(
                sampleItem(id = "1", code = "/7K9P2M8", selected = true),
                sampleItem(id = "2", code = "OP98210473", selected = true)
            )
        )
        val viewModel = KardoHomeViewModel(
            repository,
            ZxingBarcodeMatrixEncoder(),
            FakeHomePreferencesRepository(),
            FakeThemePreferencesRepository()
        )
        backgroundScope.launch(testDispatcher) { viewModel.state.collect {} }

        assertThat(viewModel.state.value.slots.map { it.id }).containsExactly("1", "2")
        assertThat(viewModel.state.value.activeSlot?.id).isEqualTo("1")
        assertThat(viewModel.state.value.activeBarcodeModules.toList()).isNotEmpty()

        viewModel.onAction(KardoHomeAction.OnSelectSlot("2"))
        assertThat(viewModel.state.value.activeSlot?.id).isEqualTo("2")

        repository.setSelectedForWidget("2", false)
        assertThat(viewModel.state.value.activeSlot?.id).isEqualTo("1")
    }

    @Test
    fun `add slot click emits NavigateToList event`() = runTest {
        val viewModel = KardoHomeViewModel(
            FakeBarcodeRepository(),
            ZxingBarcodeMatrixEncoder(),
            FakeHomePreferencesRepository(),
            FakeThemePreferencesRepository()
        )
        viewModel.onAction(KardoHomeAction.OnAddSlotClick)
        assertThat(viewModel.events.first()).isEqualTo(KardoHomeEvent.NavigateToList)
    }

    @Test
    fun `barcode click emits NavigateToPreview for active slot and does nothing when empty`() = runTest {
        val emptyViewModel = KardoHomeViewModel(
            FakeBarcodeRepository(),
            ZxingBarcodeMatrixEncoder(),
            FakeHomePreferencesRepository(),
            FakeThemePreferencesRepository()
        )
        backgroundScope.launch(testDispatcher) { emptyViewModel.state.collect {} }
        emptyViewModel.onAction(KardoHomeAction.OnBarcodeClick)

        val repository = FakeBarcodeRepository(
            listOf(
                sampleItem(id = "1", code = "/7K9P2M8", selected = true),
                sampleItem(id = "2", code = "OP98210473", selected = true)
            )
        )
        val viewModel = KardoHomeViewModel(
            repository,
            ZxingBarcodeMatrixEncoder(),
            FakeHomePreferencesRepository(),
            FakeThemePreferencesRepository()
        )
        backgroundScope.launch(testDispatcher) { viewModel.state.collect {} }

        viewModel.onAction(KardoHomeAction.OnBarcodeClick)
        assertThat(viewModel.events.first()).isEqualTo(KardoHomeEvent.NavigateToPreview("1"))

        viewModel.onAction(KardoHomeAction.OnSelectSlot("2"))
        viewModel.onAction(KardoHomeAction.OnBarcodeClick)
        assertThat(viewModel.events.first()).isEqualTo(KardoHomeEvent.NavigateToPreview("2"))
    }

    @Test
    fun `dismissing preview note updates state and persists across initial collection`() = runTest {
        val prefsRepository = FakeHomePreferencesRepository(initialDismissed = false)
        val viewModel = KardoHomeViewModel(
            FakeBarcodeRepository(),
            ZxingBarcodeMatrixEncoder(),
            prefsRepository,
            FakeThemePreferencesRepository()
        )
        backgroundScope.launch(testDispatcher) { viewModel.state.collect {} }

        assertThat(viewModel.state.value.isPreviewNoteDismissed).isFalse()
        viewModel.onAction(KardoHomeAction.OnDismissPreviewNote)
        assertThat(viewModel.state.value.isPreviewNoteDismissed).isTrue()

        val alreadyDismissedVm = KardoHomeViewModel(
            FakeBarcodeRepository(),
            ZxingBarcodeMatrixEncoder(),
            FakeHomePreferencesRepository(initialDismissed = true),
            FakeThemePreferencesRepository()
        )
        backgroundScope.launch(testDispatcher) { alreadyDismissedVm.state.collect {} }
        assertThat(alreadyDismissedVm.state.value.isPreviewNoteDismissed).isTrue()
    }

    @Test
    fun `toggling theme switches between DARK and LIGHT from SYSTEM default`() = runTest {
        val themePrefs = FakeThemePreferencesRepository()
        val viewModel = KardoHomeViewModel(
            FakeBarcodeRepository(),
            ZxingBarcodeMatrixEncoder(),
            FakeHomePreferencesRepository(),
            themePrefs
        )
        backgroundScope.launch(testDispatcher) { viewModel.state.collect {} }

        assertThat(viewModel.state.value.themeMode).isEqualTo(ThemeMode.SYSTEM)

        viewModel.onAction(KardoHomeAction.OnToggleTheme(currentlyDark = false))
        assertThat(viewModel.state.value.themeMode).isEqualTo(ThemeMode.DARK)

        viewModel.onAction(KardoHomeAction.OnToggleTheme(currentlyDark = true))
        assertThat(viewModel.state.value.themeMode).isEqualTo(ThemeMode.LIGHT)
    }
}
