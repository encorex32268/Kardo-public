package com.lihan.kardo.feature.barcode.presentation.createedit

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lihan.kardo.core.designsystem.component.KardoAddSlot
import com.lihan.kardo.core.designsystem.component.KardoAutoDetectBadge
import com.lihan.kardo.core.designsystem.component.KardoButton
import com.lihan.kardo.core.designsystem.component.KardoButtonSize
import com.lihan.kardo.core.designsystem.component.KardoButtonVariant
import com.lihan.kardo.core.designsystem.component.KardoCard
import com.lihan.kardo.core.designsystem.component.KardoCardVariant
import com.lihan.kardo.core.designsystem.component.KardoColorPicker
import com.lihan.kardo.core.designsystem.component.KardoIconButton
import com.lihan.kardo.core.designsystem.component.KardoKeytagSlot
import com.lihan.kardo.core.designsystem.component.KardoSlotSize
import com.lihan.kardo.core.designsystem.component.KardoTextField
import com.lihan.kardo.core.designsystem.component.KardoTopAppBar
import com.lihan.kardo.core.designsystem.icon.KardoCardIcon
import com.lihan.kardo.core.designsystem.icon.KardoIcons
import com.lihan.kardo.core.designsystem.theme.KardoCardTone
import com.lihan.kardo.core.designsystem.theme.KardoTheme
import com.lihan.kardo.core.presentation.ObserveAsEvents
import com.lihan.kardo.core.presentation.UiText
import com.lihan.kardo.feature.barcode.presentation.R
import com.lihan.kardo.feature.barcode.presentation.component.BarcodeDisplayCard
import com.lihan.kardo.feature.barcode.presentation.component.KardoMaxBarcodeCardWidth
import com.lihan.kardo.feature.barcode.presentation.component.KardoMaxContentWidth
import org.koin.androidx.compose.koinViewModel

@Composable
fun CreateEditRoot(
    onNavigateBack: () -> Unit,
    viewModel: CreateEditViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            CreateEditEvent.NavigateBack -> onNavigateBack()
        }
    }

    CreateEditScreen(
        state = state,
        onAction = viewModel::onAction
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEditScreen(
    state: CreateEditState,
    onAction: (CreateEditAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KardoTheme.colors
    val spacing = KardoTheme.spacing
    val typography = KardoTheme.typography
    val orderedIcons = remember(state.selectedIcon) {
        orderCardIcons(state.selectedIcon)
    }

    if (state.showDeleteConfirmation) {
        Dialog(onDismissRequest = { onAction(CreateEditAction.OnDismissDelete) }) {
            KardoCard(
                variant = KardoCardVariant.WidgetContainer,
                modifier = Modifier
                    .widthIn(max = KardoMaxBarcodeCardWidth)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(spacing.md)
                ) {
                    Text(
                        text = stringResource(R.string.delete_dialog_title),
                        style = typography.sectionTitle,
                        color = colors.textPrimary
                    )
                    Text(
                        text = stringResource(R.string.delete_dialog_message),
                        style = typography.bodyLead,
                        color = colors.textSecondary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = spacing.sm),
                        horizontalArrangement = Arrangement.spacedBy(spacing.md, Alignment.End)
                    ) {
                        KardoButton(
                            onClick = { onAction(CreateEditAction.OnDismissDelete) },
                            variant = KardoButtonVariant.Secondary,
                            size = KardoButtonSize.Small
                        ) {
                            Text(
                                text = stringResource(R.string.delete_dialog_cancel),
                                style = typography.button
                            )
                        }
                        KardoButton(
                            onClick = { onAction(CreateEditAction.OnConfirmDelete) },
                            variant = KardoButtonVariant.Danger,
                            size = KardoButtonSize.Small
                        ) {
                            Text(
                                text = stringResource(R.string.delete_dialog_confirm),
                                style = typography.button
                            )
                        }
                    }
                }
            }
        }
    }

    if (state.showIconPickerSheet) {
        ModalBottomSheet(
            onDismissRequest = { onAction(CreateEditAction.OnDismissIconPicker) },
            containerColor = colors.surfaceCanvas
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.xl)
            ) {
                Text(
                    text = stringResource(R.string.icon_picker_title),
                    style = typography.sectionTitle,
                    color = colors.textPrimary
                )
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(spacing.md),
                    verticalArrangement = Arrangement.spacedBy(spacing.md),
                    contentPadding = PaddingValues(top = spacing.lg, bottom = spacing.xxxl)
                ) {
                    items(
                        items = orderedIcons,
                        key = { it.name }
                    ) { icon ->
                        val iconLabel = stringResource(icon.labelRes)
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            KardoKeytagSlot(
                                icon = icon,
                                tone = state.selectedTone,
                                label = iconLabel,
                                isSelected = icon == state.selectedIcon,
                                slotSize = KardoSlotSize.Standard,
                                showLabel = false,
                                onClick = { onAction(CreateEditAction.OnIconSelect(icon)) }
                            )
                        }
                    }
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.surfacePage,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            KardoTopAppBar(
                title = stringResource(
                    if (state.isEditMode) R.string.edit_barcode_title else R.string.create_barcode_title
                ),
                onBackClick = { onAction(CreateEditAction.OnBackClick) },
                actions = {
                    if (state.isEditMode) {
                        KardoIconButton(
                            onClick = { onAction(CreateEditAction.OnDeleteClick) },
                            icon = KardoIcons.Delete,
                            contentDescription = stringResource(R.string.action_delete),
                            containerColor = colors.accentDanger,
                            enabled = !state.isSaving,
                            modifier = Modifier.padding(end = spacing.xxs)
                        )
                    }
                    KardoIconButton(
                        onClick = { onAction(CreateEditAction.OnSaveClick) },
                        icon = KardoIcons.Save,
                        contentDescription = stringResource(R.string.action_save),
                        containerColor = colors.accentPrimary,
                        enabled = !state.isSaving,
                        modifier = Modifier.padding(end = spacing.xs)
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.xl, vertical = spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = KardoMaxContentWidth)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacing.lg)
            ) {
                // 1. Icon & 10-Color Selection
                KardoCard(
                    variant = KardoCardVariant.FormBlock,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.lg)) {
                        Text(
                            text = stringResource(R.string.section_icon_and_color),
                            style = typography.sectionTitle,
                            color = colors.textPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            orderedIcons.take(QUICK_PICK_ICON_COUNT).forEach { icon ->
                                val iconLabel = stringResource(icon.labelRes)
                                KardoKeytagSlot(
                                    icon = icon,
                                    tone = state.selectedTone,
                                    label = iconLabel,
                                    isSelected = icon == state.selectedIcon,
                                    slotSize = KardoSlotSize.Compact,
                                    onClick = { onAction(CreateEditAction.OnIconSelect(icon)) }
                                )
                            }
                            KardoAddSlot(
                                onClick = { onAction(CreateEditAction.OnOpenIconPicker) },
                                slotSize = KardoSlotSize.Compact,
                                contentDescription = stringResource(R.string.cd_more_icons)
                            )
                        }
                        KardoColorPicker(
                            selectedTone = state.selectedTone,
                            onToneSelected = { onAction(CreateEditAction.OnToneSelect(it)) }
                        )
                    }
                }

                // 2. Content Input & Auto-Detect Badge
                KardoCard(
                    variant = KardoCardVariant.FormBlock,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.lg)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.section_content_input),
                                style = typography.sectionTitle,
                                color = colors.textPrimary
                            )
                            KardoAutoDetectBadge(
                                label = stringResource(
                                    if (state.isCarrierDetected) {
                                        R.string.badge_carrier_code39
                                    } else {
                                        R.string.badge_member_code128
                                    }
                                )
                            )
                        }

                        KardoTextField(
                            value = state.title,
                            onValueChange = { onAction(CreateEditAction.OnTitleChange(it)) },
                            placeholder = stringResource(R.string.label_title_placeholder),
                            isError = state.titleError != null,
                            errorMessage = state.titleError?.asString()
                        )

                        KardoTextField(
                            value = state.code,
                            onValueChange = { onAction(CreateEditAction.OnCodeChange(it)) },
                            placeholder = stringResource(R.string.label_code_placeholder),
                            isMono = true,
                            isError = state.codeError != null,
                            errorMessage = state.codeError?.asString()
                        )
                    }
                }

                // 3. Live Barcode Preview
                KardoCard(
                    variant = KardoCardVariant.PreviewCard,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.mdPlus)) {
                        Text(
                            text = stringResource(R.string.section_live_preview),
                            style = typography.sectionTitle,
                            color = colors.textOnCandy
                        )
                        BarcodeDisplayCard(
                            title = state.title.trim().ifEmpty {
                                stringResource(R.string.preview_default_title)
                            },
                            code = state.code.trim().ifEmpty {
                                stringResource(R.string.preview_default_code)
                            },
                            modules = state.previewModules
                        )
                    }
                }
            }
        }
    }
}

private val SamplePreviewModules = booleanArrayOf(
    true, false, true, true, false, false, true, false, true, true, true, false,
    true, false, false, true, true, false, true, false, true, true, false, true
)

@Preview(name = "Create Light", showBackground = true)
@Composable
private fun CreateEditCreateLightPreview() {
    KardoTheme(darkTheme = false) {
        CreateEditScreen(
            state = CreateEditState(
                previewModules = SamplePreviewModules
            ),
            onAction = {}
        )
    }
}

@Preview(name = "Edit Carrier Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun CreateEditCarrierDarkPreview() {
    KardoTheme(darkTheme = true) {
        CreateEditScreen(
            state = CreateEditState(
                barcodeId = "1",
                title = "手機條碼",
                code = "/7K9P2M8",
                selectedIcon = KardoCardIcon.Invoice,
                selectedTone = KardoCardTone.Coral,
                isCarrierDetected = true,
                previewModules = SamplePreviewModules
            ),
            onAction = {}
        )
    }
}

@Preview(name = "Validation Error Light", showBackground = true)
@Composable
private fun CreateEditErrorLightPreview() {
    KardoTheme(darkTheme = false) {
        CreateEditScreen(
            state = CreateEditState(
                title = "",
                code = "/中文",
                isCarrierDetected = true,
                titleError = UiText.DynamicString("請輸入條碼名稱"),
                codeError = UiText.DynamicString("載具僅支援英數與 - . $ / + % 符號"),
                previewModules = SamplePreviewModules
            ),
            onAction = {}
        )
    }
}

@Preview(name = "Create Landscape Light", widthDp = 840, heightDp = 600, showBackground = true)
@Composable
private fun CreateEditLandscapeLightPreview() {
    KardoTheme(darkTheme = false) {
        CreateEditScreen(
            state = CreateEditState(
                previewModules = SamplePreviewModules
            ),
            onAction = {}
        )
    }
}
