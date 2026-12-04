# Contract: ProductRepository

## Domain port

```kotlin
interface ProductRepository {
    /** Bootstrap categories + first page for place + delivery location. */
    suspend fun loadFirstPage(
        slug: RetailPlaceSlug,
        location: GeoPoint,
    ): ProductListPage

    /** Next category-cursor page. Throws if cursor invalid/stale. */
    suspend fun loadNextPage(
        slug: RetailPlaceSlug,
        location: GeoPoint,
        cursor: ProductListCursor,
    ): ProductListPage
}
```

Impl in `:core:data` (`ProductRepositoryImpl`). Feature Store calls this port only — no Ktor in `:feature:catalog`.

`RetailPlaceSlug` and `GeoPoint` are domain types. Feature obtains `GeoPoint` from active `DeliveryAddress` via `DeliveryAddressRepository` — **not** via inventing coordinates in data.

## Behavior

| Call | Behavior |
|------|----------|
| `loadFirstPage` | `POST /menu/goods` with `slug` + lat/lon; then `get-categories` for category at index 0; auto-skip empty categories up to a small bound; return products + next cursor |
| `loadNextPage` | `get-categories` for `cursor.categoryIndex` with same slug + lat/lon; advance cursor |
| Empty category | Prefer auto-skip inside repository (e.g. up to 5) then return |
| Network / HTTP error | Propagate; Store maps to initial vs load-more error |
| No local cache | Every `loadFirstPage` hits network |
| Unsupported slug | Do not call network; fail fast (nav should prevent) |

## Constants (POC)

| Name | Value |
|------|--------|
| Supported slugs | `evroopt`, `evroopt_super` |
| Host | `https://eda.yandex.by` |
| Location | **From caller** — no hardcoded fallback in repository |
| Page size (`max_items_count`) | `30` |
| Image size | `400x400` |

## Address gating (Store responsibility)

| Condition | Who | Behavior |
|-----------|-----|----------|
| No active address | `StoreCatalogStore` | `addressRequired`; **do not** call repository |
| Active address | `StoreCatalogStore` | map to `GeoPoint`, call repository |
| Address changes mid-list | — | YAGNI; reload on next screen entry |

## Threading

Suspend functions; called from Store executor / coroutines on background dispatcher via existing domain dispatchers pattern.
