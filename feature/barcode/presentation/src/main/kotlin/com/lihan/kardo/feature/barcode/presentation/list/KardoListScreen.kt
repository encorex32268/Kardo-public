package com.lihan.kardo.feature.barcode.presentation.list

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lihan.kardo.core.designsystem.component.KardoCard
import com.lihan.kardo.core.designsystem.component.KardoCardVariant
import com.lihan.kardo.core.designsystem.component.KardoCheckbox
import com.lihan.kardo.core.designsystem.component.KardoFloatingActionButton
import com.lihan.kardo.core.designsystem.component.KardoSyncChip
import com.lihan.kardo.core.designsystem.component.KardoTopAppBar
import com.lihan.kardo.core.designsystem.icon.KardoCardIcon
import com.lihan.kardo.core.designsystem.modifier.tactileBorderedSurface
import com.lihan.kardo.core.designsystem.theme.KardoCardTone
import com.lihan.kardo.core.designsystem.theme.KardoTheme
import com.lihan.kardo.core.presentation.ObserveAsEvents
import com.lihan.kardo.feature.barcode.presentation.R
import com.lihan.kardo.feature.barcode.presentation.component.KardoMaxContentWidth
import org.koin.androidx.compose.koinViewModel

@Composable
fun KardoListRoot(
    onNavigateBack: () -> Unit,
    onNavigateToCreate: () -> Unit,
    onNavigateToEdit: (String) -> Unit,
    viewModel: KardoListViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            KardoListEvent.NavigateBack -> onNavigateBack()
            KardoListEvent.NavigateToCreate -> onNavigateToCreate()
            is KardoListEvent.NavigateToEdit -> onNavigateToEdit(event.barcodeId)
        }
    }

    KardoListScreen(
        state = state,
        onAction = viewModel::onAction
    )
}

@Composable
fun KardoListScreen(
    state: KardoListState,
    onAction: (KardoListAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KardoTheme.colors
    val spacing = KardoTheme.spacing
    val typography = KardoTheme.typography

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.surfacePage,
        topBar = {
            KardoTopAppBar(
                title = stringResource(R.string.kardo_list_title),
                onBackClick = { onAction(KardoListAction.OnBackClick) },
                actions = {
                    KardoSyncChip(
                        label = stringResource(R.string.kardo_list_selected_count, state.selectedCount),
                        modifier = Modifier.padding(end = spacing.lg)
                    )
                }
            )
        },
        floatingActionButton = {
            KardoFloatingActionButton(
                onClick = { onAction(KardoListAction.OnAddClick) },
                contentDescription = stringResource(R.string.cd_add_barcode)
            )
        }
    ) { innerPadding ->
        if (!state.isLoading && state.items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = spacing.xxxl, vertical = spacing.lg),
                contentAlignment = Alignment.Center
            ) {
                KardoCard(
                    variant = KardoCardVariant.FormBlock,
                    modifier = Modifier
                        .widthIn(max = KardoMaxContentWidth)
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(spacing.md)
                    ) {
                        Text(
                            text = stringResource(R.string.kardo_list_empty_title),
                            style = typography.sectionTitle,
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = stringResource(R.string.kardo_list_empty_subtitle),
                            style = typography.bodyLead,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            val layoutDirection = LocalLayoutDirection.current
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .consumeWindowInsets(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                contentPadding = PaddingValues(
                    start = spacing.xl + innerPadding.calculateStartPadding(layoutDirection),
                    end = spacing.xl + innerPadding.calculateEndPadding(layoutDirection),
                    top = spacing.lg + innerPadding.calculateTopPadding(),
                    bottom = 88.dp + innerPadding.calculateBottomPadding()
                ),
                verticalArrangement = Arrangement.spacedBy(spacing.lg)
            ) {
                items(
                    items = state.items,
                    key = { it.id }
                ) { item ->
                    KardoListRow(
                        item = item,
                        onToggle = { isSelected ->
                            onAction(KardoListAction.OnToggleSelected(item.id, isSelected))
                        },
                        onClick = { onAction(KardoListAction.OnItemClick(item.id)) },
                        modifier = Modifier.widthIn(max = KardoMaxContentWidth)
                    )
                }
            }
        }
    }
}

@Composable
private fun KardoListRow(
    item: KardoListItemUi,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KardoTheme.colors
    val shapes = KardoTheme.shapes
    val spacing = KardoTheme.spacing
    val typography = KardoTheme.typography
    val borderWidth = KardoTheme.borderWidth

    KardoCard(
        variant = KardoCardVariant.ListItem,
        onClick = onClick,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.md)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .tactileBorderedSurface(
                        containerColor = item.tone.color,
                        borderColor = colors.border,
                        borderWidth = borderWidth.thin,
                        shape = shapes.md
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(item.icon.drawableRes),
                    contentDescription = null,
                    tint = colors.textOnCandy,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(spacing.xxs)
            ) {
                Text(
                    text = item.title,
                    style = typography.listTitle,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.code,
                    style = typography.listSub,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            KardoCheckbox(
                checked = item.isSelectedForWidget,
                onCheckedChange = onToggle
            )
        }
    }
}

private val SampleListItems = listOf(
    KardoListItemUi(
        id = "1",
        title = "手機條碼",
        code = "/7K9P2M8",
        icon = KardoCardIcon.Invoice,
        tone = KardoCardTone.Coral,
        isSelectedForWidget = true
    ),
    KardoListItemUi(
        id = "2",
        title = "7-ELEVEN",
        code = "OP98210473",
        icon = KardoCardIcon.SevenEleven,
        tone = KardoCardTone.Yellow,
        isSelectedForWidget = true
    ),
    KardoListItemUi(
        id = "3",
        title = "中油 VIP",
        code = "CPC5519023",
        icon = KardoCardIcon.Fuel,
        tone = KardoCardTone.Aqua,
        isSelectedForWidget = false
    )
)

@Preview(name = "Empty Light", showBackground = true)
@Composable
private fun KardoListEmptyLightPreview() {
    KardoTheme(darkTheme = false) {
        KardoListScreen(
            state = KardoListState(isLoading = false),
            onAction = {}
        )
    }
}

@Preview(name = "Empty Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun KardoListEmptyDarkPreview() {
    KardoTheme(darkTheme = true) {
        KardoListScreen(
            state = KardoListState(isLoading = false),
            onAction = {}
        )
    }
}

@Preview(name = "Populated Light", showBackground = true)
@Composable
private fun KardoListPopulatedLightPreview() {
    KardoTheme(darkTheme = false) {
        KardoListScreen(
            state = KardoListState(items = SampleListItems, isLoading = false),
            onAction = {}
        )
    }
}

@Preview(name = "Populated Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun KardoListPopulatedDarkPreview() {
    KardoTheme(darkTheme = true) {
        KardoListScreen(
            state = KardoListState(items = SampleListItems, isLoading = false),
            onAction = {}
        )
    }
}

@Preview(name = "Tablet Light", widthDp = 840, heightDp = 600, showBackground = true)
@Composable
private fun KardoListTabletLightPreview() {
    KardoTheme(darkTheme = false) {
        KardoListScreen(
            state = KardoListState(items = SampleListItems, isLoading = false),
            onAction = {}
        )
    }
}
