package com.template.app.feature.example

import com.template.app.core.db.ExampleDao
import com.template.app.core.db.ExampleEntity
import com.template.app.core.prefs.TimestampStore
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@Serializable
private data class ExampleDto(val uuid: String)

/**
 * Example implementation of [ExampleRepository]: a network call (Ktor) is fetched on [refresh],
 * cached locally (Room), and the refresh timestamp is persisted (DataStore) — the three data
 * technologies this template ships, wired behind one contract. Swap the endpoint/entity/mapping
 * for a real feature; the shape (network -> cache -> expose via Flow) is what to keep.
 */
@OptIn(ExperimentalTime::class)
class ExampleRepositoryImpl(
    private val httpClient: HttpClient,
    private val exampleDao: ExampleDao,
    private val timestampStore: TimestampStore,
) : ExampleRepository {

    override fun observeCached(): Flow<List<ExampleItem>> =
        exampleDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override val lastUpdatedAt: Flow<Instant?> =
        timestampStore.lastUpdatedEpochMillis.map { millis -> millis?.let { Instant.fromEpochMilliseconds(it) } }

    override suspend fun refresh(): Result<ExampleItem> = try {
        val dto = httpClient.get("https://httpbin.org/uuid").body<ExampleDto>()
        val now = Clock.System.now()
        val entity = ExampleEntity(
            id = now.toEpochMilliseconds(),
            content = dto.uuid,
            fetchedAtEpochMillis = now.toEpochMilliseconds(),
        )
        exampleDao.upsert(entity)
        timestampStore.setLastUpdatedNow(now.toEpochMilliseconds())
        Result.success(entity.toDomain())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}

@OptIn(ExperimentalTime::class)
private fun ExampleEntity.toDomain() = ExampleItem(
    id = id,
    content = content,
    fetchedAt = Instant.fromEpochMilliseconds(fetchedAtEpochMillis),
)
