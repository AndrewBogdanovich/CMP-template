package com.template.app.core.prefs

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okio.Path.Companion.toPath

internal const val PREFERENCES_FILE_NAME = "template_app.preferences_pb"

fun createDataStore(producePath: () -> String): DataStore<Preferences> =
    PreferenceDataStoreFactory.createWithPath(produceFile = { producePath().toPath() })

/** Contract for a small key-value store, backed by DataStore. Copy this shape for other single-value settings. */
interface TimestampStore {
    val lastUpdatedEpochMillis: Flow<Long?>
    suspend fun setLastUpdatedNow(epochMillis: Long)
}

/** Platform-specific way to resolve the DataStore file path; Android needs a Context, iOS doesn't. */
expect class PreferencesPathProducer {
    fun producePath(): String
}

class AppPreferences(private val dataStore: DataStore<Preferences>) : TimestampStore {
    private val lastUpdatedKey = longPreferencesKey("last_updated_epoch_millis")

    override val lastUpdatedEpochMillis: Flow<Long?> = dataStore.data.map { it[lastUpdatedKey] }

    override suspend fun setLastUpdatedNow(epochMillis: Long) {
        dataStore.edit { it[lastUpdatedKey] = epochMillis }
    }
}
