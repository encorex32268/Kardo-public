package com.lihan.kardo.feature.barcode.presentation.preview

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.lihan.kardo.core.designsystem.component.KardoButton
import com.lihan.kardo.core.designsystem.component.KardoButtonVariant
import com.lihan.kardo.core.designsystem.component.KardoCard
import com.lihan.kardo.core.designsystem.component.KardoCardVariant
import com.lihan.kardo.core.designsystem.component.KardoTopAppBar
import com.lihan.kardo.core.designsystem.theme.KardoTheme
import com.lihan.kardo.core.presentation.ObserveAsEvents
import com.lihan.kardo.feature.barcode.presentation.R
import com.lihan.kardo.feature.barcode.presentation.component.BarcodeDisplayCard
import com.lihan.kardo.feature.barcode.presentation.component.KardoMaxBarcodeCardWidth
import com.lihan.kardo.feature.barcode.presentation.component.ScreenBrightnessEffect
import org.koin.androidx.compose.koinViewModel

@Composable
fun BarcodePreviewRoot(
    onNavigateBack: () -> Unit,
    viewModel: BarcodePreviewViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ScreenBrightnessEffect(enabled = true)

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            BarcodePreviewEvent.NavigateBack -> onNavigateBack()
        }
    }

    BarcodePreviewScreen(
        state = state,
        onAction = viewModel::onAction
    )
}

@Composable
fun BarcodePreviewScreen(
    state: BarcodePreviewState,
    onAction: (BarcodePreviewAction) -> Unit,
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
                title = stringResource(R.string.barcode_preview_title),
                onBackClick = { onAction(BarcodePreviewAction.OnBackClick) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.xl, vertical = spacing.lg),
            contentAlignment = Alignment.Center
        ) {
            when {
                state.isLoading -> Unit
                state.isNotFound -> {
                    KardoCard(
                        variant = KardoCardVariant.FormBlock,
                        modifier = Modifier
                            .widthIn(max = KardoMaxBarcodeCardWidth)
                            .fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(spacing.md)
                        ) {
                            Text(
                                text = stringResource(R.string.barcode_preview_not_found_title),
                                style = typography.sectionTitle,
                                color = colors.textPrimary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = stringResource(R.string.barcode_preview_not_found_subtitle),
                                style = typography.bodyLead,
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center
                            )
                            KardoButton(
                                onClick = { onAction(BarcodePreviewAction.OnBackClick) },
                                variant = KardoButtonVariant.Primary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = spacing.sm)
                            ) {
                                Text(text = stringResource(R.string.barcode_preview_back_action))
                            }
                        }
                    }
                }

                else -> {
                    KardoCard(
                        variant = KardoCardVariant.WidgetContainer,
                        modifier = Modifier
                            .widthIn(max = KardoMaxBarcodeCardWidth)
                            .fillMaxWidth()
                    ) {
                        BarcodeDisplayCard(
                            title = state.title,
                            code = state.code,
                            modules = state.barcodeModules
                        )
                    }
                }
            }
        }
    }
}

private val SamplePreviewModules = booleanArrayOf(
    true, false, true, true, false, false, true, false, true, true, true, false,
    true, false, false, true, true, false, true, false, true, true, false, true,
    false, false, true, true, false, true, false, true, true, false, false, true,
    true, false, true, false, true, true, false, false, true, false, true, true
)

@Preview(name = "Preview Light", showBackground = true)
@Composable
private fun BarcodePreviewLightPreview() {
    KardoTheme(darkTheme = false) {
        BarcodePreviewScreen(
            state = BarcodePreviewState(
                title = "手機條碼",
                code = "/7K9P2M8",
                barcodeModules = SamplePreviewModules,
                isLoading = false,
                isNotFound = false
            ),
            onAction = {}
        )
    }
}

@Preview(name = "Preview Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun BarcodePreviewDarkPreview() {
    KardoTheme(darkTheme = true) {
        BarcodePreviewScreen(
            state = BarcodePreviewState(
                title = "7-ELEVEN 會員",
                code = "OP98210473",
                barcodeModules = SamplePreviewModules,
                isLoading = false,
                isNotFound = false
            ),
            onAction = {}
        )
    }
}

@Preview(name = "Not Found Light", showBackground = true)
@Composable
private fun BarcodePreviewNotFoundLightPreview() {
    KardoTheme(darkTheme = false) {
        BarcodePreviewScreen(
            state = BarcodePreviewState(
                isLoading = false,
                isNotFound = true
            ),
            onAction = {}
        )
    }
}

@Preview(name = "Not Found Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun BarcodePreviewNotFoundDarkPreview() {
    KardoTheme(darkTheme = true) {
        BarcodePreviewScreen(
            state = BarcodePreviewState(
                isLoading = false,
                isNotFound = true
            ),
            onAction = {}
        )
    }
}

@Preview(name = "Preview Landscape Light", widthDp = 800, heightDp = 360, showBackground = true)
@Composable
private fun BarcodePreviewLandscapeLightPreview() {
    KardoTheme(darkTheme = false) {
        BarcodePreviewScreen(
            state = BarcodePreviewState(
                title = "手機條碼",
                code = "/7K9P2M8",
                barcodeModules = SamplePreviewModules,
                isLoading = false,
                isNotFound = false
            ),
            onAction = {}
        )
    }
}
