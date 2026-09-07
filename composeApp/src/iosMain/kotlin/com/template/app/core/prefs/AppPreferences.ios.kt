package com.template.app.core.prefs

import com.template.app.core.iosDocumentDirectoryPath

actual class PreferencesPathProducer {
    actual fun producePath(): String = iosDocumentDirectoryPath() + "/" + PREFERENCES_FILE_NAME
}
