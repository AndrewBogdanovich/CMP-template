package com.template.app.core.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "example_item")
data class ExampleEntity(
    @PrimaryKey val id: Long,
    val content: String,
    val fetchedAtEpochMillis: Long,
)
