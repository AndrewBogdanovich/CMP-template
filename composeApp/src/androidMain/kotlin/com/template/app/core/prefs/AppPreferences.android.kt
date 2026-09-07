package com.template.app.core.prefs

import android.content.Context

actual class PreferencesPathProducer(private val context: Context) {
    actual fun producePath(): String =
        context.applicationContext.filesDir.resolve(PREFERENCES_FILE_NAME).absolutePath
}
