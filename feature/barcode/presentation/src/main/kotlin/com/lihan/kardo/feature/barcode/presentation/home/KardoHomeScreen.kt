package com.lihan.kardo.feature.barcode.presentation.home

import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lihan.kardo.core.designsystem.component.KardoAddSlot
import com.lihan.kardo.core.designsystem.component.KardoCard
import com.lihan.kardo.core.designsystem.component.KardoCardVariant
import com.lihan.kardo.core.designsystem.component.KardoIconButton
import com.lihan.kardo.core.designsystem.component.KardoKeytagSlot
import com.lihan.kardo.core.designsystem.component.KardoTopAppBar
import com.lihan.kardo.core.designsystem.icon.KardoCardIcon
import com.lihan.kardo.core.designsystem.icon.KardoIcons
import com.lihan.kardo.core.designsystem.theme.KardoCardTone
import com.lihan.kardo.core.designsystem.theme.KardoTheme
import com.lihan.kardo.core.domain.ThemeMode
import com.lihan.kardo.core.presentation.ObserveAsEvents
import com.lihan.kardo.feature.barcode.presentation.R
import com.lihan.kardo.feature.barcode.presentation.component.BarcodeDisplayCard
import com.lihan.kardo.feature.barcode.presentation.component.KardoMaxBarcodeCardWidth
import org.koin.androidx.compose.koinViewModel

@Composable
fun KardoHomeRoot(
    onNavigateToList: () -> Unit,
    onNavigateToPreview: (String) -> Unit,
    viewModel: KardoHomeViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            KardoHomeEvent.NavigateToList -> onNavigateToList()
            is KardoHomeEvent.NavigateToPreview -> onNavigateToPreview(event.barcodeId)
        }
    }

    KardoHomeScreen(
        state = state,
        onAction = viewModel::onAction
    )
}

@Composable
fun KardoHomeScreen(
    state: KardoHomeState,
    onAction: (KardoHomeAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KardoTheme.colors
    val spacing = KardoTheme.spacing
    val typography = KardoTheme.typography
    val systemDark = isSystemInDarkTheme()
    val isDarkTheme = when (state.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.surfacePage,
        topBar = {
            KardoTopAppBar(
                title = stringResource(R.string.kardo_home_title),
                actions = {
                    KardoIconButton(
                        onClick = {
                            onAction(KardoHomeAction.OnToggleTheme(currentlyDark = isDarkTheme))
                        },
                        icon = if (isDarkTheme) KardoIcons.Sun else KardoIcons.Moon,
                        contentDescription = stringResource(
                            if (isDarkTheme) {
                                R.string.cd_switch_to_light_theme
                            } else {
                                R.string.cd_switch_to_dark_theme
                            }
                        ),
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
                    .widthIn(max = KardoMaxBarcodeCardWidth)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacing.xl)
            ) {
                KardoCard(
                    variant = KardoCardVariant.WidgetContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val activeSlot = state.activeSlot
                    if (activeSlot != null) {
                        BarcodeDisplayCard(
                            title = activeSlot.title,
                            code = activeSlot.code,
                            modules = state.activeBarcodeModules,
                            onClick = { onAction(KardoHomeAction.OnBarcodeClick) }
                        )
                    } else {
                        KardoCard(
                            variant = KardoCardVariant.BarcodeBox,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 84.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.kardo_home_empty_hint),
                                    style = typography.cardLabel,
                                    color = colors.textBarcode,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = spacing.xl),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.md)
                    ) {
                        LazyRow(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(spacing.md),
                            contentPadding = PaddingValues(horizontal = spacing.xs, vertical = spacing.xs),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            items(
                                items = state.slots,
                                key = { it.id }
                            ) { slot ->
                                KardoKeytagSlot(
                                    icon = slot.icon,
                                    tone = slot.tone,
                                    label = slot.title,
                                    isSelected = slot.id == state.activeSlot?.id,
                                    onClick = { onAction(KardoHomeAction.OnSelectSlot(slot.id)) }
                                )
                            }
                        }

                        KardoAddSlot(
                            onClick = { onAction(KardoHomeAction.OnAddSlotClick) },
                            modifier = Modifier.padding(vertical = spacing.xs)
                        )
                    }
                }

                if (!state.isLoading && !state.isPreviewNoteDismissed) {
                    KardoCard(
                        variant = KardoCardVariant.DeckNote,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                        ) {
                            Text(
                                text = stringResource(R.string.kardo_home_preview_note),
                                style = typography.bodyLead,
                                color = colors.textOnCandy,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { onAction(KardoHomeAction.OnDismissPreviewNote) }
                            ) {
                                Icon(
                                    painter = KardoIcons.Close,
                                    contentDescription = stringResource(R.string.cd_dismiss_preview_note),
                                    tint = colors.textOnCandy
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private val SampleHomeModules = booleanArrayOf(
    true, false, true, true, false, false, true, false, true, true, true, false,
    true, false, false, true, true, false, true, false, true, true, false, true
)

private val SampleHomeSlots = listOf(
    KardoHomeSlotUi(
        id = "1",
        title = "手機條碼",
        code = "/7K9P2M8",
        icon = KardoCardIcon.Invoice,
        tone = KardoCardTone.Coral
    ),
    KardoHomeSlotUi(
        id = "2",
        title = "7-11",
        code = "OP98210473",
        icon = KardoCardIcon.SevenEleven,
        tone = KardoCardTone.Yellow
    ),
    KardoHomeSlotUi(
        id = "3",
        title = "全家",
        code = "FM20485910",
        icon = KardoCardIcon.FamilyMart,
        tone = KardoCardTone.Mint
    )
)

@Preview(name = "Empty Light", showBackground = true)
@Composable
private fun KardoHomeEmptyLightPreview() {
    KardoTheme(darkTheme = false) {
        KardoHomeScreen(
            state = KardoHomeState(isLoading = false),
            onAction = {}
        )
    }
}

@Preview(name = "Empty Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun KardoHomeEmptyDarkPreview() {
    KardoTheme(darkTheme = true) {
        KardoHomeScreen(
            state = KardoHomeState(isLoading = false),
            onAction = {}
        )
    }
}

@Preview(name = "Populated Light", showBackground = true)
@Composable
private fun KardoHomePopulatedLightPreview() {
    KardoTheme(darkTheme = false) {
        KardoHomeScreen(
            state = KardoHomeState(
                slots = SampleHomeSlots,
                activeSlotId = "1",
                activeBarcodeModules = SampleHomeModules,
                isLoading = false
            ),
            onAction = {}
        )
    }
}

@Preview(name = "Populated Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun KardoHomePopulatedDarkPreview() {
    KardoTheme(darkTheme = true) {
        KardoHomeScreen(
            state = KardoHomeState(
                slots = SampleHomeSlots,
                activeSlotId = "2",
                activeBarcodeModules = SampleHomeModules,
                isLoading = false
            ),
            onAction = {}
        )
    }
}

@Preview(name = "Landscape Light", widthDp = 800, heightDp = 360, showBackground = true)
@Composable
private fun KardoHomeLandscapeLightPreview() {
    KardoTheme(darkTheme = false) {
        KardoHomeScreen(
            state = KardoHomeState(
                slots = SampleHomeSlots,
                activeSlotId = "1",
                activeBarcodeModules = SampleHomeModules,
                isLoading = false
            ),
            onAction = {}
        )
    }
}
