package com.template.app.core.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ExampleDao {
    @Query("SELECT * FROM example_item ORDER BY fetchedAtEpochMillis DESC")
    fun observeAll(): Flow<List<ExampleEntity>>

    @Upsert
    suspend fun upsert(entity: ExampleEntity)

    @Query("DELETE FROM example_item")
    suspend fun clear()
}
