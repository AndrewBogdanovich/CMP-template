package com.pp.food.app.data.prefs

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okio.Path.Companion.toPath

internal const val PREFERENCES_FILE_NAME = "food_app.preferences_pb"

fun createDataStore(producePath: () -> String): DataStore<Preferences> =
    PreferenceDataStoreFactory.createWithPath(produceFile = { producePath().toPath() })

expect class PreferencesPathProducer {
    fun producePath(): String
}

/** Thin DataStore wrapper — add typed accessors here as settings appear. */
class AppPreferences(private val dataStore: DataStore<Preferences>) {
    private val themeModeKey = stringPreferencesKey("theme_mode")

    val themeMode: Flow<String?> = dataStore.data.map { it[themeModeKey] }

    suspend fun setThemeMode(value: String) {
        dataStore.edit { it[themeModeKey] = value }
    }
}
