package com.pp.food.app.feature.catalog.di

import com.pp.food.app.feature.catalog.presentation.CatalogStoreFactory
import com.pp.food.app.feature.catalog.presentation.CatalogViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val catalogModule = module {
    factoryOf(::CatalogStoreFactory)
    viewModelOf(::CatalogViewModel)
}
