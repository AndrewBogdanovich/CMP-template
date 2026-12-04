package com.pp.food.app.feature.settings.di

import com.pp.food.app.feature.settings.presentation.SettingsStoreFactory
import com.pp.food.app.feature.settings.presentation.SettingsViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val settingsModule = module {
    factoryOf(::SettingsStoreFactory)
    viewModelOf(::SettingsViewModel)
}
