package com.lihan.kardo.feature.barcode.presentation.component

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lihan.kardo.core.designsystem.component.KardoCard
import com.lihan.kardo.core.designsystem.component.KardoCardVariant
import com.lihan.kardo.core.designsystem.theme.KardoPalette
import com.lihan.kardo.core.designsystem.theme.KardoTheme
import com.lihan.kardo.feature.barcode.presentation.R

private const val BARCODE_QUIET_ZONE_MODULES = 0
private val BARCODE_MAX_MODULE_WIDTH = 2.4.dp
private val BARCODE_MAX_WIDTH = 298.dp

/**
 * Renders 1D barcode modules on a scan-first pure white surface using dark ink bars.
 */
@Composable
fun BarcodeCanvas(
    modules: BooleanArray,
    modifier: Modifier = Modifier,
    barHeight: Dp = 40.dp
) {
    val barColor = KardoTheme.colors.textBarcode
    val backgroundColor = KardoTheme.colors.surfaceBarcode

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight)
    ) {
        drawRect(color = backgroundColor)
        if (modules.isEmpty()) return@Canvas

        val totalModules = modules.size + BARCODE_QUIET_ZONE_MODULES * 2
        val targetWidthPx = minOf(
            size.width,
            BARCODE_MAX_WIDTH.toPx(),
            totalModules * BARCODE_MAX_MODULE_WIDTH.toPx()
        )
        val moduleWidth = targetWidthPx / totalModules.toFloat()
        val startOffsetX = (size.width - targetWidthPx) / 2f
        var index = 0
        while (index < modules.size) {
            if (modules[index]) {
                val start = index
                while (index < modules.size && modules[index]) {
                    index++
                }
                val runLength = index - start
                drawRect(
                    color = barColor,
                    topLeft = Offset(
                        x = startOffsetX + (BARCODE_QUIET_ZONE_MODULES + start) * moduleWidth,
                        y = 0f
                    ),
                    size = Size(width = runLength * moduleWidth + 0.5f, height = size.height)
                )
            } else {
                index++
            }
        }
    }
}

/**
 * Scan-first barcode card with centered 1D barcode bars on top, title at bottom-left,
 * and barcode string at bottom-right. Never displays a carrier/member category tag.
 */
@Composable
fun BarcodeDisplayCard(
    title: String,
    code: String,
    modules: BooleanArray,
    modifier: Modifier = Modifier,
    barcodeHeight: Dp = 40.dp,
    onClick: (() -> Unit)? = null
) {
    val colors = KardoTheme.colors
    val typography = KardoTheme.typography
    val spacing = KardoTheme.spacing

    val barcodeMaxWidth = if (modules.isEmpty()) {
        BARCODE_MAX_WIDTH
    } else {
        minOf(BARCODE_MAX_WIDTH, (modules.size * BARCODE_MAX_MODULE_WIDTH.value).dp)
    }

    KardoCard(
        variant = KardoCardVariant.BarcodeBox,
        onClick = onClick,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            KardoBrandPill()
            Spacer(modifier = Modifier.height(spacing.md))
            BarcodeCanvas(
                modules = modules,
                barHeight = barcodeHeight,
                modifier = Modifier
                    .widthIn(max = barcodeMaxWidth)
                    .fillMaxWidth()
            )
            Row(
                modifier = Modifier
                    .widthIn(max = barcodeMaxWidth)
                    .fillMaxWidth()
                    .padding(top = spacing.xs),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = typography.cardLabel,
                    color = colors.textBarcode,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = spacing.md)
                )
                Text(
                    text = code,
                    style = typography.monoTop,
                    color = colors.textBarcode,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun KardoBrandPill() {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(KardoPalette.Yellow400)
            .border(width = 1.5.dp, color = KardoPalette.Zinc900, shape = CircleShape)
            .padding(horizontal = 10.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.barcode_card_brand_name),
            style = KardoTheme.typography.cardLabel.copy(
                fontSize = 10.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            ),
            color = KardoPalette.Zinc900,
            maxLines = 1
        )
    }
}

private val SampleBarcodeModules = booleanArrayOf(
    true, false, true, true, false, false, true, false, true, true, true, false,
    true, false, false, true, true, false, true, false, true, true, false, true,
    false, false, true, true, false, true, false, true, true, false, false, true,
    true, false, true, false, true, true, false, false, true, false, true, true
)

@Preview(name = "BarcodeDisplayCard Light", showBackground = true)
@Composable
private fun BarcodeDisplayCardLightPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            Column(modifier = Modifier.padding(12.dp)) {
                BarcodeDisplayCard(
                    title = "手機條碼",
                    code = "/7K9P2M8",
                    modules = SampleBarcodeModules
                )
            }
        }
    }
}

@Preview(name = "BarcodeDisplayCard Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun BarcodeDisplayCardDarkPreview() {
    KardoTheme(darkTheme = true) {
        Surface(color = KardoTheme.colors.surfacePage) {
            Column(modifier = Modifier.padding(12.dp)) {
                BarcodeDisplayCard(
                    title = "7-ELEVEN 會員",
                    code = "OP98210473",
                    modules = SampleBarcodeModules
                )
            }
        }
    }
}

@Preview(name = "BarcodeDisplayCard Enlarged Light", showBackground = true)
@Composable
private fun BarcodeDisplayCardEnlargedPreview() {
    KardoTheme(darkTheme = false) {
        Surface(color = KardoTheme.colors.surfacePage) {
            Column(modifier = Modifier.padding(12.dp)) {
                BarcodeDisplayCard(
                    title = "手機條碼",
                    code = "/7K9P2M8",
                    modules = SampleBarcodeModules,
                    barcodeHeight = 120.dp,
                    onClick = {}
                )
            }
        }
    }
}
