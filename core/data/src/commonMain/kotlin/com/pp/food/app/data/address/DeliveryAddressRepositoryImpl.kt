package com.pp.food.app.data.address

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.pp.food.app.data.db.AppDatabase
import com.pp.food.app.domain.DomainDispatchers
import com.pp.food.app.domain.address.AddressRepositoryException
import com.pp.food.app.domain.address.DeliveryAddress
import com.pp.food.app.domain.address.DeliveryAddressRepository
import com.pp.food.app.domain.address.NewDeliveryAddress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class DeliveryAddressRepositoryImpl(
    private val database: AppDatabase,
    private val dispatchers: DomainDispatchers,
) : DeliveryAddressRepository {
    private val queries get() = database.deliveryAddressQueries

    override fun observeAll(): Flow<List<DeliveryAddress>> =
        queries.selectAllNewestFirst()
            .asFlow()
            .mapToList(dispatchers.io)
            .map { rows -> rows.map { it.toDomain() } }

    override fun observeActive(): Flow<DeliveryAddress?> =
        queries.selectActive()
            .asFlow()
            .mapToOneOrNull(dispatchers.io)
            .map { it?.toDomain() }

    override suspend fun count(): Int =
        withContext(dispatchers.io) {
            queries.countAll().executeAsOne().toInt()
        }

    override suspend fun saveAsActive(draft: NewDeliveryAddress): DeliveryAddress =
        withContext(dispatchers.io) {
            val city = displayPartOrNull(draft.city)
                ?: throw AddressRepositoryException.Validation("Город обязателен")
            val street = displayPartOrNull(draft.street)
                ?: throw AddressRepositoryException.Validation("Улица обязательна")
            val house = displayPartOrNull(draft.house)
                ?: throw AddressRepositoryException.Validation("Дом обязателен")
            val building = displayPartOrNull(draft.building)

            val cityKey = normalizeAddressPart(city)
            val streetKey = normalizeAddressPart(street)
            val houseKey = normalizeAddressPart(house)
            val buildingKey = normalizeAddressPart(building)

            val existing = queries.selectAllNewestFirst().executeAsList().firstOrNull { row ->
                normalizeAddressPart(row.city) == cityKey &&
                    normalizeAddressPart(row.street) == streetKey &&
                    normalizeAddressPart(row.house) == houseKey &&
                    normalizeAddressPart(row.building) == buildingKey
            }
            if (existing != null) {
                database.transaction {
                    queries.clearActive()
                    queries.setActiveById(existing.id)
                }
                return@withContext queries.selectById(existing.id).executeAsOne().toDomain()
            }

            if (queries.countAll().executeAsOne() >= 10L) {
                throw AddressRepositoryException.LimitReached()
            }

            val now = currentEpochMs()
            database.transaction {
                queries.clearActive()
                queries.insertAddress(
                    city = city,
                    street = street,
                    house = house,
                    building = building,
                    latitude = draft.latitude,
                    longitude = draft.longitude,
                    is_active = 1,
                    created_at_epoch_ms = now,
                )
            }
            queries.selectAllNewestFirst().executeAsList().first().toDomain()
        }

    override suspend fun setActive(id: Long) =
        withContext(dispatchers.io) {
            val row = queries.selectById(id).executeAsOneOrNull()
                ?: throw AddressRepositoryException.NotFound()
            database.transaction {
                queries.clearActive()
                queries.setActiveById(row.id)
            }
        }

    override suspend fun delete(id: Long) =
        withContext(dispatchers.io) {
            val all = queries.selectAllNewestFirst().executeAsList()
            val index = all.indexOfFirst { it.id == id }
            if (index < 0) return@withContext
            val deleted = all[index]
            queries.deleteById(id)
            if (deleted.is_active == 0L) return@withContext
            val remaining = queries.selectAllNewestFirst().executeAsList()
            if (remaining.isEmpty()) return@withContext
            val next = remaining.getOrNull(index) ?: remaining.first()
            database.transaction {
                queries.clearActive()
                queries.setActiveById(next.id)
            }
        }

    private fun currentEpochMs(): Long =
        kotlin.time.Clock.System.now().toEpochMilliseconds()
}
