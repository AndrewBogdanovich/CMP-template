package com.pp.food.app.di

import com.pp.food.app.data.db.DatabaseDriverFactory
import com.pp.food.app.data.location.AndroidDeviceLocationProvider
import com.pp.food.app.data.prefs.PreferencesPathProducer
import com.pp.food.app.domain.address.DeviceLocationProvider
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformModule(): Module = module {
    single { DatabaseDriverFactory(androidContext()) }
    single { PreferencesPathProducer(androidContext()) }
    single<DeviceLocationProvider> { AndroidDeviceLocationProvider(androidContext()) }
}
