package com.template.app.core.db

import androidx.room.Room
import androidx.room.RoomDatabase
import com.template.app.core.iosDocumentDirectoryPath

actual class DatabaseBuilderFactory {
    actual fun create(): RoomDatabase.Builder<AppDatabase> {
        val dbFilePath = iosDocumentDirectoryPath() + "/" + DATABASE_FILE_NAME
        return Room.databaseBuilder<AppDatabase>(name = dbFilePath)
    }
}
