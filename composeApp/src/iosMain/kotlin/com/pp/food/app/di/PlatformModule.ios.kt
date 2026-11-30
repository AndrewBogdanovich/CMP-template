package com.pp.food.app.di

import com.pp.food.app.data.db.DatabaseDriverFactory
import com.pp.food.app.data.location.IosDeviceLocationProvider
import com.pp.food.app.data.prefs.PreferencesPathProducer
import com.pp.food.app.domain.address.DeviceLocationProvider
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformModule(): Module = module {
    single { DatabaseDriverFactory() }
    single { PreferencesPathProducer() }
    single<DeviceLocationProvider> { IosDeviceLocationProvider() }
}
