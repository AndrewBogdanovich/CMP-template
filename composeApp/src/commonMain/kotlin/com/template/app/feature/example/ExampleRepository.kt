package com.template.app.feature.example

import kotlinx.coroutines.flow.Flow
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/**
 * Contract for a feature repository. Copy this shape for a new feature: one suspend function
 * that performs the write/refresh side effect, one Flow that exposes the current read state.
 */
@OptIn(ExperimentalTime::class)
interface ExampleRepository {
    fun observeCached(): Flow<List<ExampleItem>>
    val lastUpdatedAt: Flow<Instant?>
    suspend fun refresh(): Result<ExampleItem>
}
