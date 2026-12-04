package com.pp.food.app.di

import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import com.pp.food.app.data.di.dataModule
import com.pp.food.app.feature.addresses.di.addressesModule
import com.pp.food.app.feature.catalog.di.catalogModule
import com.pp.food.app.feature.home.di.homeModule
import com.pp.food.app.feature.recipes.di.recipesModule
import com.pp.food.app.feature.settings.di.settingsModule
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

private val appModule = module {
    single<StoreFactory> { DefaultStoreFactory() }
}

fun initKoin(platformModule: Module, appDeclaration: KoinAppDeclaration = {}) {
    startKoin {
        appDeclaration()
        modules(
            appModule,
            dataModule,
            homeModule,
            addressesModule,
            catalogModule,
            recipesModule,
            settingsModule,
            platformModule,
        )
    }
}
