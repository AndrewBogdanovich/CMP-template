package com.pp.food.app.feature.addresses.di

import com.pp.food.app.feature.addresses.presentation.list.AddressListStoreFactory
import com.pp.food.app.feature.addresses.presentation.list.AddressListViewModel
import com.pp.food.app.feature.addresses.presentation.picker.AddressPickerStoreFactory
import com.pp.food.app.feature.addresses.presentation.picker.AddressPickerViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val addressesModule = module {
    factoryOf(::AddressListStoreFactory)
    viewModelOf(::AddressListViewModel)
    factoryOf(::AddressPickerStoreFactory)
    viewModelOf(::AddressPickerViewModel)
}
