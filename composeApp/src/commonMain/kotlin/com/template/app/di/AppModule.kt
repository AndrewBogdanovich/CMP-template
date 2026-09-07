package com.template.app.di

import com.template.app.core.db.DatabaseBuilderFactory
import com.template.app.core.db.getRoomDatabase
import com.template.app.core.network.createHttpClient
import com.template.app.core.prefs.AppPreferences
import com.template.app.core.prefs.PreferencesPathProducer
import com.template.app.core.prefs.TimestampStore
import com.template.app.core.prefs.createDataStore
import com.template.app.feature.example.ExampleRepository
import com.template.app.feature.example.ExampleRepositoryImpl
import com.template.app.feature.example.ExampleViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

private val networkModule = module {
    single { createHttpClient() }
}

private val databaseModule = module {
    single { getRoomDatabase(get<DatabaseBuilderFactory>().create()) }
    single { get<com.template.app.core.db.AppDatabase>().exampleDao() }
}

private val preferencesModule = module {
    single { createDataStore { get<PreferencesPathProducer>().producePath() } }
    single { AppPreferences(get()) } bind TimestampStore::class
}

private val repositoryModule = module {
    single<ExampleRepository> { ExampleRepositoryImpl(get(), get(), get()) }
}

private val viewModelModule = module {
    viewModelOf(::ExampleViewModel)
}

val commonModules = listOf(networkModule, databaseModule, preferencesModule, repositoryModule, viewModelModule)
