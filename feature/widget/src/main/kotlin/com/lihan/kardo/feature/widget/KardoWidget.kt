package com.lihan.kardo.feature.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.graphics.Bitmap
import android.widget.RemoteViews
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.LocalSize
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.currentState
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import com.lihan.kardo.core.domain.Result
import com.lihan.kardo.feature.barcode.domain.BarcodeMatrixEncoder
import com.lihan.kardo.feature.barcode.domain.BarcodeRepository
import com.lihan.kardo.feature.barcode.domain.model.BarcodeItem
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import org.koin.core.context.GlobalContext

class KardoWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = KardoWidget()
}

class KardoWidget : GlanceAppWidget() {

    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val koin = GlobalContext.getOrNull()
        val repository = koin?.getOrNull<BarcodeRepository>()
        val encoder = koin?.getOrNull<BarcodeMatrixEncoder>()

        val itemsFlow = repository?.observeSelectedBarcodes() ?: flowOf(emptyList())
        val initialItems = runCatching { itemsFlow.first() }.getOrDefault(emptyList())

        // Session-level cache hoisted outside provideContent so SizeMode.Exact
        // orientation passes share a single RGB_565 barcode Bitmap without re-encoding.
        var cachedBitmapKey: Triple<Int, String, String>? = null
        var cachedBarcode: RenderedBarcode? = null

        provideContent {
            val prefs = currentState<Preferences>()
            val revision = prefs[KEY_WIDGET_REVISION] ?: 0
            val savedSelectedId = prefs[KEY_SELECTED_BARCODE_ID]
            val savedPageIndex = prefs[KEY_PAGE_INDEX] ?: 0
            val size = LocalSize.current

            val items by itemsFlow.collectAsState(initial = initialItems)
            val layoutConfig = WidgetLayoutConfig.fromSize(
                widthDp = size.width.value,
                heightDp = size.height.value,
                hasPinnedCarrier = items.any { it.isCarrier }
            )
            val resolved = WidgetStateResolver.resolve(
                items = items,
                savedSelectedId = savedSelectedId,
                savedPageIndex = savedPageIndex,
                maxVisibleSlots = layoutConfig.maxVisibleSlots
            )

            val activeItem = resolved.activeItem
            val renderedBarcode = if (activeItem != null && encoder != null) {
                val cacheKey = Triple(revision, activeItem.id, activeItem.code)
                if (cacheKey != cachedBitmapKey) {
                    cachedBitmapKey = cacheKey
                    cachedBarcode = encodeBarcodeBitmap(context, encoder, activeItem)
                }
                cachedBarcode
            } else {
                cachedBitmapKey = null
                cachedBarcode = null
                null
            }

            KardoWidgetContent(
                context = context,
                resolved = resolved,
                layoutConfig = layoutConfig,
                barcodeBitmap = renderedBarcode?.bitmap,
                barcodeModuleCount = renderedBarcode?.moduleCount ?: 0
            )
        }
    }

    override fun onCompositionError(
        context: Context,
        glanceId: GlanceId,
        appWidgetId: Int,
        throwable: Throwable
    ) {
        val fallback = RemoteViews(context.packageName, android.R.layout.simple_list_item_1).apply {
            setTextViewText(android.R.id.text1, context.getString(R.string.kardo_widget_error_fallback))
        }
        AppWidgetManager.getInstance(context).updateAppWidget(appWidgetId, fallback)
    }

    private fun encodeBarcodeBitmap(
        context: Context,
        encoder: BarcodeMatrixEncoder,
        item: BarcodeItem
    ): RenderedBarcode? {
        return when (val encoded = encoder.encode(item.code, item.format)) {
            is Result.Success -> {
                val bitmap = BarcodeBitmapRenderer.render(
                    context = context,
                    modules = encoded.data,
                    distinctImageCount = 1
                ) ?: return null
                RenderedBarcode(
                    bitmap = bitmap,
                    moduleCount = encoded.data.size
                )
            }

            is Result.Error -> null
        }
    }

    private data class RenderedBarcode(
        val bitmap: Bitmap,
        val moduleCount: Int
    )

    companion object {
        val KEY_SELECTED_BARCODE_ID = stringPreferencesKey("selected_barcode_id")
        val KEY_PAGE_INDEX = intPreferencesKey("slot_page_index")
        val KEY_WIDGET_REVISION = intPreferencesKey("widget_revision")
    }
}
