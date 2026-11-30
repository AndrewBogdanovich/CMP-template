package com.pp.food.app.data.db

import app.cash.sqldelight.db.SqlDriver

internal const val DATABASE_FILE_NAME = "food_app.db"

expect class DatabaseDriverFactory {
    fun create(): SqlDriver
}

fun createAppDatabase(driverFactory: DatabaseDriverFactory): AppDatabase =
    AppDatabase(driverFactory.create())
