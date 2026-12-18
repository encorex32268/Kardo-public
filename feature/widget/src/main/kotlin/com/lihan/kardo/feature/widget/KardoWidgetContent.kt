package com.lihan.kardo.feature.widget

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.Action
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.layout.wrapContentHeight
import androidx.glance.preview.ExperimentalGlancePreviewApi
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider as SingleColorProvider
import com.lihan.kardo.core.designsystem.R as DesignSystemR
import com.lihan.kardo.core.designsystem.icon.KardoCardIcon
import com.lihan.kardo.core.designsystem.theme.KardoCardTone
import com.lihan.kardo.core.designsystem.theme.KardoPalette
import com.lihan.kardo.feature.barcode.domain.model.BarcodeIconKey
import com.lihan.kardo.feature.barcode.domain.model.BarcodeItem
import com.lihan.kardo.feature.barcode.domain.model.BarcodeToneKey

@Composable
internal fun KardoWidgetContent(
    context: Context,
    resolved: WidgetResolvedState,
    layoutConfig: WidgetLayoutConfig,
    barcodeBitmap: Bitmap?,
    barcodeModuleCount: Int = 0
) {
    val listDeepLinkAction = createListDeepLinkAction(context)
    val barcodeDeepLinkAction = resolved.activeItem?.let { item ->
        createBarcodeDeepLinkAction(context, item.id)
    }

    if (layoutConfig.showBarcodeText) {
        Box(
            modifier = GlanceModifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .background(ImageProvider(R.drawable.bg_kardo_widget_container))
                    .padding(start = 10.dp, top = 10.dp, end = 12.dp, bottom = 11.dp)
            ) {
                BarcodeSection(
                    context = context,
                    activeItem = resolved.activeItem,
                    barcodeBitmap = barcodeBitmap,
                    barcodeModuleCount = barcodeModuleCount,
                    barcodeAvailableWidthDp = layoutConfig.barcodeAvailableWidthDp,
                    barcodeHeightDp = layoutConfig.barcodeHeightDp,
                    showBarcodeText = true,
                    onBarcodeClick = barcodeDeepLinkAction,
                    onEmptyClick = listDeepLinkAction,
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                )

                Spacer(modifier = GlanceModifier.height(8.dp))

                BottomSlotStrip(
                    context = context,
                    resolved = resolved,
                    layoutConfig = layoutConfig,
                    onEditListClick = listDeepLinkAction
                )
            }
        }
    } else {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ImageProvider(R.drawable.bg_kardo_widget_container))
                .padding(start = 10.dp, top = 10.dp, end = 12.dp, bottom = 8.dp)
        ) {
            BarcodeSection(
                context = context,
                activeItem = resolved.activeItem,
                barcodeBitmap = barcodeBitmap,
                barcodeModuleCount = barcodeModuleCount,
                barcodeAvailableWidthDp = layoutConfig.barcodeAvailableWidthDp,
                barcodeHeightDp = layoutConfig.barcodeHeightDp,
                showBarcodeText = false,
                onBarcodeClick = barcodeDeepLinkAction,
                onEmptyClick = listDeepLinkAction,
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .defaultWeight()
            )

            Spacer(modifier = GlanceModifier.height(6.dp))

            BottomSlotStrip(
                context = context,
                resolved = resolved,
                layoutConfig = layoutConfig,
                onEditListClick = listDeepLinkAction
            )
        }
    }
}

@Composable
private fun BarcodeSection(
    context: Context,
    activeItem: BarcodeItem?,
    barcodeBitmap: Bitmap?,
    barcodeModuleCount: Int,
    barcodeAvailableWidthDp: Float,
    barcodeHeightDp: Int,
    showBarcodeText: Boolean,
    onBarcodeClick: Action?,
    onEmptyClick: Action?,
    modifier: GlanceModifier = GlanceModifier
) {
    val clickAction = if (activeItem != null) onBarcodeClick else onEmptyClick
    val boxModifier = modifier
        .background(ImageProvider(R.drawable.bg_kardo_widget_barcode_box))
        .let { base ->
            if (showBarcodeText) {
                base.padding(start = 16.dp, top = 10.dp, end = 16.dp, bottom = 10.dp)
            } else {
                base.padding(horizontal = 16.dp, vertical = 6.dp)
            }
        }
        .let { base ->
            if (clickAction != null) base.clickable(clickAction) else base
        }
    val barcodeDisplayWidthDp = WidgetBitmapUtils.calculateBarcodeDisplayWidthDp(
        availableWidthDp = barcodeAvailableWidthDp,
        moduleCount = barcodeModuleCount
    )

    if (activeItem != null) {
        if (showBarcodeText) {
            Column(
                modifier = boxModifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                KardoBrandPill(
                    brandName = context.getString(R.string.kardo_widget_brand_name)
                )
                Spacer(modifier = GlanceModifier.height(8.dp))
                if (barcodeBitmap != null) {
                    Image(
                        provider = ImageProvider(barcodeBitmap),
                        contentDescription = context.getString(
                            R.string.kardo_widget_barcode_content_description,
                            activeItem.title
                        ),
                        contentScale = ContentScale.FillBounds,
                        modifier = GlanceModifier
                            .width(barcodeDisplayWidthDp.dp)
                            .height(barcodeHeightDp.dp)
                    )
                } else {
                    Spacer(modifier = GlanceModifier.height(barcodeHeightDp.dp))
                }

                Spacer(modifier = GlanceModifier.height(4.dp))

                Row(
                    modifier = GlanceModifier.width(barcodeDisplayWidthDp.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = activeItem.title,
                        maxLines = 1,
                        style = TextStyle(
                            color = SingleColorProvider(KardoPalette.Zinc900),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = GlanceModifier.defaultWeight()
                    )
                    Spacer(modifier = GlanceModifier.width(8.dp))
                    Text(
                        text = activeItem.code,
                        maxLines = 1,
                        style = TextStyle(
                            color = SingleColorProvider(KardoPalette.Zinc900),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                }
            }
        } else {
            Box(
                modifier = boxModifier,
                contentAlignment = Alignment.Center
            ) {
                if (barcodeBitmap != null) {
                    Image(
                        provider = ImageProvider(barcodeBitmap),
                        contentDescription = context.getString(
                            R.string.kardo_widget_barcode_content_description,
                            activeItem.title
                        ),
                        contentScale = ContentScale.FillBounds,
                        modifier = GlanceModifier
                            .width(barcodeDisplayWidthDp.dp)
                            .fillMaxHeight()
                    )
                }
            }
        }
    } else {
        Box(
            modifier = if (showBarcodeText) boxModifier.height(84.dp) else boxModifier,
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = context.getString(R.string.kardo_widget_empty_hint),
                style = TextStyle(
                    color = SingleColorProvider(KardoPalette.Zinc900),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            )
        }
    }
}

@Composable
private fun KardoBrandPill(
    brandName: String
) {
    Box(
        modifier = GlanceModifier
            .background(ImageProvider(R.drawable.bg_kardo_widget_brand_pill))
            .padding(horizontal = 10.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = brandName,
            maxLines = 1,
            style = TextStyle(
                color = SingleColorProvider(KardoPalette.Zinc900),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
private fun BottomSlotStrip(
    context: Context,
    resolved: WidgetResolvedState,
    layoutConfig: WidgetLayoutConfig,
    onEditListClick: Action
) {
    val slotSize = layoutConfig.slotSizeDp.dp
    val paginationWidth = layoutConfig.paginationWidthDp.dp
    val slotGap = layoutConfig.slotGapDp.dp
    val paginationGap = layoutConfig.paginationGapDp.dp
    val dividerGap = layoutConfig.dividerGapDp.dp
    val dividerHeight = if (layoutConfig.isCompactSlot) 20.dp else 24.dp
    val cornerRadius = if (layoutConfig.isCompactSlot) 11.dp else 14.dp
    val innerCornerRadius = if (layoutConfig.isCompactSlot) 9.dp else 12.dp
    val iconSize = if (layoutConfig.isCompactSlot) 18.dp else 20.dp

    Row(
        modifier = GlanceModifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val pinnedCarrier = resolved.pinnedCarrier
        if (pinnedCarrier != null) {
            SlotItem(
                item = pinnedCarrier,
                isSelected = pinnedCarrier.id == resolved.activeItem?.id,
                slotSize = slotSize,
                cornerRadius = cornerRadius,
                innerCornerRadius = innerCornerRadius,
                iconSize = iconSize,
                onClick = actionRunCallback<SelectBarcodeAction>(
                    actionParametersOf(
                        SelectBarcodeAction.KEY_BARCODE_ID to pinnedCarrier.id
                    )
                )
            )
            if (resolved.visibleItems.isNotEmpty()) {
                ZoneDivider(gapDp = dividerGap, heightDp = dividerHeight)
            }
        }

        Row(
            modifier = GlanceModifier.defaultWeight(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            resolved.visibleItems.forEachIndexed { index, item ->
                val isSelected = item.id == resolved.activeItem?.id
                val selectAction = actionRunCallback<SelectBarcodeAction>(
                    actionParametersOf(
                        SelectBarcodeAction.KEY_BARCODE_ID to item.id
                    )
                )
                Box(
                    modifier = if (index < resolved.visibleItems.lastIndex) {
                        GlanceModifier.padding(end = slotGap)
                    } else {
                        GlanceModifier
                    }
                ) {
                    SlotItem(
                        item = item,
                        isSelected = isSelected,
                        slotSize = slotSize,
                        cornerRadius = cornerRadius,
                        innerCornerRadius = innerCornerRadius,
                        iconSize = iconSize,
                        onClick = selectAction
                    )
                }
            }

            if (resolved.activeItem == null) {
                AddSlotButton(
                    contentDescription = context.getString(R.string.kardo_widget_add_content_description),
                    slotSize = slotSize,
                    iconSize = iconSize,
                    onClick = onEditListClick
                )
            }

            Spacer(modifier = GlanceModifier.defaultWeight())

            if (resolved.totalPages > 1) {
                val nextTargetPage = (resolved.currentPage + 1) % resolved.totalPages
                Box(modifier = GlanceModifier.padding(start = paginationGap)) {
                    CyclicPaginationButton(
                        contentDescription = context.getString(R.string.kardo_widget_next_page_content_description),
                        widthDp = paginationWidth,
                        heightDp = slotSize,
                        currentPage = resolved.currentPage,
                        totalPages = resolved.totalPages,
                        isCompact = layoutConfig.isCompactSlot,
                        onClick = actionParametersOf(
                            ChangePageAction.KEY_TARGET_PAGE to nextTargetPage
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun ZoneDivider(
    gapDp: androidx.compose.ui.unit.Dp,
    heightDp: androidx.compose.ui.unit.Dp
) {
    Box(
        modifier = GlanceModifier.padding(horizontal = gapDp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = GlanceModifier
                .width(1.dp)
                .height(heightDp)
                .background(
                    ColorProvider(
                        day = KardoPalette.Zinc400,
                        night = KardoPalette.DarkTextMuted
                    )
                )
        ) {}
    }
}

@Composable
private fun SlotItem(
    item: BarcodeItem,
    isSelected: Boolean,
    slotSize: androidx.compose.ui.unit.Dp,
    cornerRadius: androidx.compose.ui.unit.Dp,
    innerCornerRadius: androidx.compose.ui.unit.Dp,
    iconSize: androidx.compose.ui.unit.Dp,
    onClick: Action
) {
    val iconRes = item.icon.toDrawableRes()
    val toneColor = item.tone.toColor()

    if (isSelected) {
        Box(
            modifier = GlanceModifier
                .size(slotSize)
                .background(
                    ColorProvider(
                        day = KardoPalette.Zinc900,
                        night = KardoPalette.DarkTextPrimary
                    )
                )
                .cornerRadius(cornerRadius)
                .padding(2.dp)
                .clickable(onClick),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(SingleColorProvider(toneColor))
                    .cornerRadius(innerCornerRadius),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    provider = ImageProvider(iconRes),
                    contentDescription = item.title,
                    colorFilter = ColorFilter.tint(SingleColorProvider(KardoPalette.Zinc900)),
                    modifier = GlanceModifier.size(iconSize)
                )
            }
        }
    } else {
        Box(
            modifier = GlanceModifier
                .size(slotSize)
                .background(ImageProvider(R.drawable.bg_kardo_widget_slot_unselected))
                .clickable(onClick),
            contentAlignment = Alignment.Center
        ) {
            Image(
                provider = ImageProvider(iconRes),
                contentDescription = item.title,
                colorFilter = ColorFilter.tint(
                    ColorProvider(
                        day = KardoPalette.Zinc900,
                        night = KardoPalette.DarkTextPrimary
                    )
                ),
                modifier = GlanceModifier.size(iconSize)
            )
        }
    }
}

@Composable
private fun AddSlotButton(
    contentDescription: String,
    slotSize: androidx.compose.ui.unit.Dp,
    iconSize: androidx.compose.ui.unit.Dp,
    onClick: Action?
) {
    val modifier = GlanceModifier
        .size(slotSize)
        .background(ImageProvider(R.drawable.bg_kardo_widget_slot_add))
        .let { base -> if (onClick != null) base.clickable(onClick) else base }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Image(
            provider = ImageProvider(DesignSystemR.drawable.ic_add),
            contentDescription = contentDescription,
            colorFilter = ColorFilter.tint(
                ColorProvider(
                    day = KardoPalette.Zinc900,
                    night = KardoPalette.DarkTextPrimary
                )
            ),
            modifier = GlanceModifier.size(iconSize)
        )
    }
}

@Composable
private fun CyclicPaginationButton(
    contentDescription: String,
    widthDp: androidx.compose.ui.unit.Dp,
    heightDp: androidx.compose.ui.unit.Dp,
    currentPage: Int,
    totalPages: Int,
    isCompact: Boolean,
    onClick: androidx.glance.action.ActionParameters
) {
    Box(
        modifier = GlanceModifier
            .width(widthDp)
            .height(heightDp)
            .background(ImageProvider(R.drawable.bg_kardo_widget_slot_unselected))
            .clickable(actionRunCallback<ChangePageAction>(onClick)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                provider = ImageProvider(R.drawable.ic_widget_chevron_right),
                contentDescription = contentDescription,
                colorFilter = ColorFilter.tint(
                    ColorProvider(
                        day = KardoPalette.Zinc900,
                        night = KardoPalette.DarkTextPrimary
                    )
                ),
                modifier = GlanceModifier.size(if (isCompact) 14.dp else 16.dp)
            )
            Text(
                text = "${currentPage + 1}/$totalPages",
                maxLines = 1,
                style = TextStyle(
                    color = ColorProvider(
                        day = KardoPalette.Zinc600,
                        night = KardoPalette.DarkTextSecondary
                    ),
                    fontSize = if (isCompact) 8.sp else 9.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

private fun createBarcodeDeepLinkAction(context: Context, barcodeId: String): Action {
    val intent = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("kardo://barcode/${Uri.encode(barcodeId)}?boostBrightness=true")
    )
        .setPackage(context.packageName)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
    return actionStartActivity(intent)
}

private fun createListDeepLinkAction(context: Context): Action {
    val intent = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("kardo://list")
    )
        .setPackage(context.packageName)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
    return actionStartActivity(intent)
}

@DrawableRes
private fun BarcodeIconKey.toDrawableRes(): Int {
    return when (this) {
        BarcodeIconKey.INVOICE -> KardoCardIcon.Invoice.drawableRes
        BarcodeIconKey.SEVEN_ELEVEN -> KardoCardIcon.SevenEleven.drawableRes
        BarcodeIconKey.FAMILY_MART -> KardoCardIcon.FamilyMart.drawableRes
        BarcodeIconKey.PX_MART -> KardoCardIcon.PxMart.drawableRes
        BarcodeIconKey.COFFEE -> KardoCardIcon.Coffee.drawableRes
        BarcodeIconKey.FUEL -> KardoCardIcon.Fuel.drawableRes
        BarcodeIconKey.SHOPPING_BAG -> KardoCardIcon.ShoppingBag.drawableRes
        BarcodeIconKey.SUPERMARKET -> KardoCardIcon.Supermarket.drawableRes
        BarcodeIconKey.STORE -> KardoCardIcon.Store.drawableRes
        BarcodeIconKey.TAG -> KardoCardIcon.Tag.drawableRes
        BarcodeIconKey.UTENSILS -> KardoCardIcon.Utensils.drawableRes
        BarcodeIconKey.CUP_SODA -> KardoCardIcon.CupSoda.drawableRes
        BarcodeIconKey.CAKE -> KardoCardIcon.Cake.drawableRes
        BarcodeIconKey.CAR -> KardoCardIcon.Car.drawableRes
        BarcodeIconKey.TRAIN -> KardoCardIcon.Train.drawableRes
        BarcodeIconKey.BIKE -> KardoCardIcon.Bike.drawableRes
        BarcodeIconKey.PILL -> KardoCardIcon.Pill.drawableRes
        BarcodeIconKey.HEART -> KardoCardIcon.Heart.drawableRes
        BarcodeIconKey.DUMBBELL -> KardoCardIcon.Dumbbell.drawableRes
        BarcodeIconKey.PAW_PRINT -> KardoCardIcon.PawPrint.drawableRes
        BarcodeIconKey.FILM -> KardoCardIcon.Film.drawableRes
        BarcodeIconKey.BOOK_OPEN -> KardoCardIcon.BookOpen.drawableRes
        BarcodeIconKey.GAMEPAD -> KardoCardIcon.Gamepad.drawableRes
        BarcodeIconKey.GIFT -> KardoCardIcon.Gift.drawableRes
    }
}

private fun BarcodeToneKey.toColor(): Color {
    return when (this) {
        BarcodeToneKey.YELLOW -> KardoCardTone.Yellow.color
        BarcodeToneKey.PEACH -> KardoCardTone.Peach.color
        BarcodeToneKey.CORAL -> KardoCardTone.Coral.color
        BarcodeToneKey.PINK -> KardoCardTone.Pink.color
        BarcodeToneKey.LILAC -> KardoCardTone.Lilac.color
        BarcodeToneKey.SKY -> KardoCardTone.Sky.color
        BarcodeToneKey.AQUA -> KardoCardTone.Aqua.color
        BarcodeToneKey.MINT -> KardoCardTone.Mint.color
        BarcodeToneKey.LIME -> KardoCardTone.Lime.color
        BarcodeToneKey.CLOUD -> KardoCardTone.Cloud.color
    }
}

@OptIn(ExperimentalGlancePreviewApi::class)
@MediumWidgetPreview
@Composable
private fun KardoWidgetEmptyPreview() {
    val context = LocalContext.current
    KardoWidgetContent(
        context = context,
        resolved = WidgetResolvedState(
            activeItem = null,
            pinnedCarrier = null,
            visibleItems = emptyList(),
            currentPage = 0,
            totalPages = 0,
            hasPrevPage = false,
            hasNextPage = false
        ),
        layoutConfig = WidgetLayoutConfig.fromSize(widthDp = 360f, heightDp = 224f),
        barcodeBitmap = null
    )
}

@OptIn(ExperimentalGlancePreviewApi::class)
@MediumWidgetPreview
@LargeWidgetPreview
@Composable
private fun KardoWidgetPopulatedPreview() {
    val context = LocalContext.current
    val sampleItems = listOf(
        BarcodeItem(
            id = "1",
            title = "手機條碼",
            code = "/7K9P2M8",
            icon = BarcodeIconKey.INVOICE,
            tone = BarcodeToneKey.CORAL,
            isSelectedForWidget = true,
            createdAtEpochMillis = 1000L
        ),
        BarcodeItem(
            id = "2",
            title = "7-ELEVEN",
            code = "OP98210473",
            icon = BarcodeIconKey.SEVEN_ELEVEN,
            tone = BarcodeToneKey.YELLOW,
            isSelectedForWidget = true,
            createdAtEpochMillis = 2000L
        ),
        BarcodeItem(
            id = "3",
            title = "全家",
            code = "FM20485910",
            icon = BarcodeIconKey.FAMILY_MART,
            tone = BarcodeToneKey.MINT,
            isSelectedForWidget = true,
            createdAtEpochMillis = 3000L
        )
    )
    val previewBitmap = Bitmap.createBitmap(120, 32, Bitmap.Config.RGB_565).apply {
        eraseColor(AndroidColor.WHITE)
    }
    KardoWidgetContent(
        context = context,
        resolved = WidgetStateResolver.resolve(
            items = sampleItems,
            savedSelectedId = "1",
            savedPageIndex = 0,
            maxVisibleSlots = 4
        ),
        layoutConfig = WidgetLayoutConfig.fromSize(
            widthDp = 360f,
            heightDp = 224f,
            hasPinnedCarrier = true
        ),
        barcodeBitmap = previewBitmap,
        barcodeModuleCount = 129
    )
}
