package com.lihan.kardo.feature.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import com.lihan.kardo.feature.barcode.domain.WidgetSyncNotifier
import kotlinx.coroutines.CancellationException

internal interface WidgetUpdateDriver {
    suspend fun updateAllWidgets()
}

internal class GlanceWidgetUpdateDriver(
    private val context: Context
) : WidgetUpdateDriver {
    override suspend fun updateAllWidgets() {
        val manager = GlanceAppWidgetManager(context)
        val glanceIds = manager.getGlanceIds(KardoWidget::class.java)
        val widget = KardoWidget()
        for (glanceId in glanceIds) {
            updateAppWidgetState(context, glanceId) { prefs ->
                prefs[KardoWidget.KEY_WIDGET_REVISION] =
                    (prefs[KardoWidget.KEY_WIDGET_REVISION] ?: 0) + 1
            }
            widget.update(context, glanceId)
        }
    }
}

internal class GlanceWidgetSyncNotifier(
    private val driver: WidgetUpdateDriver
) : WidgetSyncNotifier {
    override suspend fun notifyWidgetDataChanged() {
        try {
            driver.updateAllWidgets()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Do not fail Room mutations if the launcher/AppWidgetService is temporarily unavailable.
        }
    }
}
