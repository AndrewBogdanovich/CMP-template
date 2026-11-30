package com.pp.food.app.feature.home.di

import com.pp.food.app.feature.home.presentation.HomeStoreFactory
import com.pp.food.app.feature.home.presentation.HomeViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val homeModule = module {
    factoryOf(::HomeStoreFactory)
    viewModelOf(::HomeViewModel)
}
