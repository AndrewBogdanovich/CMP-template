package com.pp.food.app.data.di

import com.pp.food.app.data.address.DeliveryAddressRepositoryImpl
import com.pp.food.app.data.address.GeocodingRepositoryImpl
import com.pp.food.app.data.catalog.ProductRepositoryImpl
import com.pp.food.app.data.db.DatabaseDriverFactory
import com.pp.food.app.data.db.createAppDatabase
import com.pp.food.app.data.network.createHttpClient
import com.pp.food.app.data.prefs.AppPreferences
import com.pp.food.app.data.prefs.PreferencesPathProducer
import com.pp.food.app.data.prefs.createDataStore
import com.pp.food.app.domain.DomainDispatchers
import com.pp.food.app.domain.address.DeliveryAddressRepository
import com.pp.food.app.domain.address.GeocodingRepository
import com.pp.food.app.domain.catalog.ProductRepository
import org.koin.dsl.module

val dataModule = module {
    single { DomainDispatchers() }
    single { createHttpClient() }
    single { createAppDatabase(get<DatabaseDriverFactory>()) }
    single { createDataStore { get<PreferencesPathProducer>().producePath() } }
    single { AppPreferences(get()) }
    single<DeliveryAddressRepository> { DeliveryAddressRepositoryImpl(get(), get()) }
    single<GeocodingRepository> { GeocodingRepositoryImpl(get(), get()) }
    single<ProductRepository> { ProductRepositoryImpl(get(), get()) }
}
