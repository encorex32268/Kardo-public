package com.lihan.kardo.feature.barcode.presentation.di

import com.lihan.kardo.feature.barcode.presentation.createedit.CreateEditViewModel
import com.lihan.kardo.feature.barcode.presentation.home.KardoHomeViewModel
import com.lihan.kardo.feature.barcode.presentation.list.KardoListViewModel
import com.lihan.kardo.feature.barcode.presentation.preview.BarcodePreviewViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val barcodePresentationModule = module {
    viewModelOf(::KardoHomeViewModel)
    viewModelOf(::KardoListViewModel)
    viewModelOf(::CreateEditViewModel)
    viewModelOf(::BarcodePreviewViewModel)
}
