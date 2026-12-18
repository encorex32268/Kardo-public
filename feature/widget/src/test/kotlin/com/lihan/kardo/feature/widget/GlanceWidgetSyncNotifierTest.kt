package com.lihan.kardo.feature.widget

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isTrue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class GlanceWidgetSyncNotifierTest {

    @Test
    fun `notifyWidgetDataChanged delegates to driver`() = runTest {
        var calls = 0
        val notifier = GlanceWidgetSyncNotifier(
            driver = object : WidgetUpdateDriver {
                override suspend fun updateAllWidgets() {
                    calls++
                }
            }
        )

        notifier.notifyWidgetDataChanged()
        notifier.notifyWidgetDataChanged()

        assertThat(calls).isEqualTo(2)
    }

    @Test
    fun `notifyWidgetDataChanged swallows non-fatal driver exceptions`() = runTest {
        val notifier = GlanceWidgetSyncNotifier(
            driver = object : WidgetUpdateDriver {
                override suspend fun updateAllWidgets() {
                    throw IllegalStateException("AppWidgetService unavailable")
                }
            }
        )

        notifier.notifyWidgetDataChanged()
        assertThat(true).isTrue()
    }

    @Test
    fun `notifyWidgetDataChanged rethrows CancellationException`() = runTest {
        val notifier = GlanceWidgetSyncNotifier(
            driver = object : WidgetUpdateDriver {
                override suspend fun updateAllWidgets() {
                    throw CancellationException("cancelled")
                }
            }
        )

        var caughtCancellation = false
        try {
            notifier.notifyWidgetDataChanged()
        } catch (_: CancellationException) {
            caughtCancellation = true
        }

        assertThat(caughtCancellation).isTrue()
    }
}
