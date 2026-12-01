# Data Model: Evroopt Product List

**Feature**: `003-evroopt-product-list` | **Date**: 2026-12-01

## Domain entities

### EvrooptProduct

In-memory catalog row for the list card.

| Field | Type | Rules |
|-------|------|--------|
| `id` | `String` | Required; stable within session (`public_id` / `uid` / stringified `id`) |
| `name` | `String` | Required; non-blank after trim; if blank skip item in mapper |
| `priceLabel` | `String` | Required for UI; formatted display (“4.15 р.”) or «Цена недоступна» |
| `imageUrl` | `String?` | Absolute URL with `{w}x{h}` already substituted; null → placeholder |

No persistence. Equality by `id` for optional dedupe when appending pages.

### ProductCategoryRef

Internal bootstrap cursor material (may stay in data layer or as domain value used only by repository).

| Field | Type | Rules |
|-------|------|--------|
| `id` | `Long` | Remote category id |
| `name` | `String` | Optional for logging; not shown in v1 UI |

### ProductListPage

One pagination step result.

| Field | Type | Rules |
|-------|------|--------|
| `products` | `List<EvrooptProduct>` | May be empty (caller advances / retries) |
| `nextCursor` | `ProductListCursor?` | Null ⇒ no more pages |
| `hasMore` | `Boolean` | `nextCursor != null` |

### ProductListCursor

Opaque-to-UI pagination token owned by repository.

| Field | Type | Rules |
|-------|------|--------|
| `categoryIndex` | `Int` | Next root category index to fetch (`0..n`) |
| `rootCategoryIds` | `List<Long>` | Snapshot from bootstrap (session-scoped) |

UI/Store should treat cursor as opaque: only pass back to `loadPage(cursor)`.

## Repository operations

See [contracts/product-repository.md](./contracts/product-repository.md).

Conceptual flow:

1. `loadFirstPage()` → bootstrap categories if needed → fetch first non-empty category page (or empty list + hasMore)
2. `loadNextPage(cursor)` → fetch next category’s products
3. Errors → throw / Result failure; Store maps to first-load error vs load-more error

## UI state (CatalogStore) — logical fields

| Field | Meaning |
|-------|---------|
| `products` | Accumulated list |
| `isInitialLoading` | First page in flight |
| `isLoadingMore` | Subsequent page in flight |
| `initialError` | First-load failure message / flag |
| `loadMoreError` | End-of-list retry affordance |
| `cursor` / `hasMore` | Pagination |
| `isEmpty` | Finished first load, zero products, no error |

## State transitions

```text
[Idle] --Open--> [InitialLoading]
[InitialLoading] --ok, items--> [Content]
[InitialLoading] --ok, empty, !hasMore--> [Empty]
[InitialLoading] --fail--> [InitialError]
[InitialError] --Retry--> [InitialLoading]
[Content] --NearEnd, hasMore, !inFlight--> [Content + LoadingMore]
[Content + LoadingMore] --ok--> [Content] (append)
[Content + LoadingMore] --fail--> [Content + LoadMoreError]
[Content + LoadMoreError] --RetryMore--> [Content + LoadingMore]
[Content] --!hasMore--> [Content] (no further requests)
```

Leave screen → dispose Store; re-enter → full reload (no cache).

## Validation / mapping rules

- Skip items with blank `name`
- Price: `decimalPrice` → label; else integer `price`; else fallback string
- Image: null/blank URL → `imageUrl = null`
- Dedupe on append by `id` (keep first) to handle unstable overlaps
- Adult-only items: include in POC list (no filter) unless product policy changes later
