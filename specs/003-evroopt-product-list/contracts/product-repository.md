# Contract: ProductRepository

## Domain port

```kotlin
interface ProductRepository {
    /** Bootstrap categories + first page of products. */
    suspend fun loadFirstPage(): ProductListPage

    /** Next category-cursor page. Throws if cursor invalid/stale. */
    suspend fun loadNextPage(cursor: ProductListCursor): ProductListPage
}
```

Impl in `:core:data` (`ProductRepositoryImpl`). Feature Store calls this port only — no Ktor in `:feature:catalog`.

## Behavior

| Call | Behavior |
|------|----------|
| `loadFirstPage` | `POST /menu/goods` for root categories; then `get-categories` for category at index 0 (and optionally advance until first non-empty page or exhaustion); return products + next cursor |
| `loadNextPage` | `get-categories` for `cursor.categoryIndex`; return products; next cursor = index+1 if more categories remain |
| Empty category | Return `products = emptyList()` with advanced cursor / `hasMore` still true if categories remain — Store may auto-request next page once, or show load-more; prefer **auto-skip empty categories inside repository** up to a small bound (e.g. 5) to avoid blank flickers, then return |
| Network / HTTP error | Propagate as exception (or sealed failure); Store maps to initial vs load-more error |
| No local cache | Every `loadFirstPage` hits network |

## Constants (POC)

| Name | Value |
|------|--------|
| Place slug | `evroopt` |
| Host | `https://eda.yandex.by` |
| Fixed location | lat `53.93302`, lon `27.472979` |
| Page size (`max_items_count`) | `30` |
| Image size | `400x400` |

## Threading

Suspend functions; called from Store executor / coroutines on background dispatcher via existing domain dispatchers pattern.
