# Contract: DeliveryAddressRepository

**Package (logical)**: `com.pp.food.app.domain.address`  
**Impl**: `:core:data` → `DeliveryAddressRepositoryImpl`  
**Consumers**: `:feature:home`, `:feature:addresses` (via domain only)

## Interface (logical)

```kotlin
interface DeliveryAddressRepository {
    fun observeAll(): Flow<List<DeliveryAddress>>      // newest first
    fun observeActive(): Flow<DeliveryAddress?>
    suspend fun count(): Int
    suspend fun saveAsActive(draft: NewDeliveryAddress): DeliveryAddress
    suspend fun setActive(id: Long)
    suspend fun delete(id: Long)
}

data class NewDeliveryAddress(
    val city: String,
    val street: String,
    val house: String,
    val building: String?,
    val latitude: Double,
    val longitude: Double,
)
```

## Behavioral contract

### `saveAsActive`

1. Validate non-blank city, street, house; normalize fields.
2. If duplicate exists → set that row active; return it (no insert).
3. Else if `count() >= 10` → fail with domain error `AddressLimitReached`.
4. Else insert row, set as sole active, return entity.

### `setActive`

1. Unknown id → fail `NotFound`.
2. Transaction: clear all `is_active`, set target `is_active = 1`.

### `delete`

1. Unknown id → no-op or `NotFound` (prefer idempotent no-op).
2. If deleted was inactive → done.
3. If deleted was active and others remain → activate **next** in newest-first list order after the deleted index; if none after, activate **first** remaining.
4. If deleted was last → no active row.

### Flows

- Emit on any change; initial emit current snapshot.
- Ordering: `created_at_epoch_ms DESC`, `id DESC`.

## Errors (domain)

| Type | When |
|------|------|
| `AddressValidationError` | Missing required fields |
| `AddressLimitReached` | Insert would exceed 10 |
| `NotFound` | setActive unknown id |

No Android/iOS/SQL types leak through this interface.
