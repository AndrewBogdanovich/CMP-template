package com.template.app.di

import com.template.app.core.db.DatabaseBuilderFactory
import com.template.app.core.prefs.PreferencesPathProducer
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformModule(): Module = module {
    single { DatabaseBuilderFactory(androidContext()) }
    single { PreferencesPathProducer(androidContext()) }
}
