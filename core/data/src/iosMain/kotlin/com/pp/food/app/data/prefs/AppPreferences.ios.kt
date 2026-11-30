package com.pp.food.app.data.prefs

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

actual class PreferencesPathProducer {
    @OptIn(ExperimentalForeignApi::class)
    actual fun producePath(): String {
        val documentDirectory = NSFileManager.defaultManager.URLForDirectory(
            directory = NSDocumentDirectory,
            inDomain = NSUserDomainMask,
            appropriateForURL = null,
            create = false,
            error = null,
        )
        val path = requireNotNull(documentDirectory?.path) { "Could not resolve iOS document directory" }
        return "$path/$PREFERENCES_FILE_NAME"
    }
}
