package com.lihan.kardo.feature.widget.di

import com.lihan.kardo.feature.barcode.domain.WidgetSyncNotifier
import com.lihan.kardo.feature.widget.GlanceWidgetSyncNotifier
import com.lihan.kardo.feature.widget.GlanceWidgetUpdateDriver
import com.lihan.kardo.feature.widget.WidgetUpdateDriver
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val widgetModule = module {
    single<WidgetUpdateDriver> { GlanceWidgetUpdateDriver(androidContext()) }
    singleOf(::GlanceWidgetSyncNotifier) bind WidgetSyncNotifier::class
}
