package com.template.app.feature.example

import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/** Domain model — what the rest of the app works with, independent of the network DTO or the DB row shape. */
@OptIn(ExperimentalTime::class)
data class ExampleItem(
    val id: Long,
    val content: String,
    val fetchedAt: Instant,
)
