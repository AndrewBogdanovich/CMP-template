package com.pp.food.app.data.db

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver

actual class DatabaseDriverFactory(private val context: Context) {
    actual fun create(): SqlDriver =
        AndroidSqliteDriver(
            schema = AppDatabase.Schema,
            context = context.applicationContext,
            name = DATABASE_FILE_NAME,
        )
}
