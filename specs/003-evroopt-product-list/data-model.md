# Data Model: Catalog (Evroopt + Evroopt Super)

**Feature**: `003-evroopt-product-list` | **Date**: 2026-12-04

## Domain entities

### RetailPlaceSlug

Opaque place id for Yandex retail requests.

| Value | Display (card) |
|-------|----------------|
| `evroopt` | Евроопт |
| `evroopt_super` | Евроопт Супер |

Type: enum or value class wrapping `String`. Invalid nav slug → error / pop back.

### CatalogStoreCard

Fixed card on catalog home (in-memory; not from network in v1 expansion).

| Field | Type | Rules |
|-------|------|--------|
| `slug` | `RetailPlaceSlug` | Required; one of the two supported values |
| `title` | `String` | Required; non-blank |
| `imageUrl` | `String?` | Optional absolute URL or null → placeholder |

Equality by `slug`.

### CatalogProduct

In-memory catalog row for the list card (formerly `EvrooptProduct`).

| Field | Type | Rules |
|-------|------|--------|
| `id` | `String` | Required; stable within session (`public_id` / `uid` / stringified `id`) |
| `name` | `String` | Required; non-blank after trim; blank → skip in mapper |
| `priceLabel` | `String` | Required for UI; formatted (“4.15 р.”) or «Цена недоступна» |
| `imageUrl` | `String?` | Absolute URL with `{w}x{h}` substituted; null → placeholder |

No persistence. Equality by `id` for dedupe when appending pages.

### ProductCategoryRef

Internal bootstrap cursor material (data layer or repository-private).

| Field | Type | Rules |
|-------|------|--------|
| `id` | `Long` | Remote category id |
| `name` | `String` | Optional for logging; not shown in v1 UI |

### ProductListPage

One pagination step result.

| Field | Type | Rules |
|-------|------|--------|
| `products` | `List<CatalogProduct>` | May be empty |
| `nextCursor` | `ProductListCursor?` | Null ⇒ no more pages |
| `hasMore` | `Boolean` | `nextCursor != null` |

### ProductListCursor

Opaque-to-UI pagination token owned by repository; **scoped to one slug+location session**.

| Field | Type | Rules |
|-------|------|--------|
| `categoryIndex` | `Int` | Next root category index (`0..n`) |
| `rootCategoryIds` | `List<Long>` | Snapshot from bootstrap for this slug+coords |

UI/Store treats cursor as opaque: only pass back to `loadNextPage`.

### DeliveryLocation (reuse)

Not owned by catalog. Use existing `DeliveryAddress.latitude` / `longitude` or domain `GeoPoint` when calling `ProductRepository`. Catalog never persists addresses.

## Relationships

```text
CatalogStoreCard (1) --slug--> Store product session
Store product session --requires--> active DeliveryAddress (GeoPoint)
ProductRepository.load*(slug, location) --> ProductListPage --> CatalogProduct*
```

## Repository operations

See [contracts/product-repository.md](./contracts/product-repository.md).

1. Resolve active address → `GeoPoint` (or AddressRequired)
2. `loadFirstPage(slug, location)` → bootstrap + first non-empty page
3. `loadNextPage(slug, location, cursor)` → next category products
4. Errors → Store maps to initial vs load-more error

## UI state

### CatalogHomeStore

| Field | Meaning |
|-------|---------|
| `cards` | List of `CatalogStoreCard` (fixed two) |

Optional: no loading/error if cards are local constants.

### StoreCatalogStore

| Field | Meaning |
|-------|---------|
| `slug` / `title` | Selected place |
| `products` | Accumulated list |
| `isInitialLoading` | First page in flight |
| `isLoadingMore` | Subsequent page in flight |
| `initialError` | First-load failure |
| `loadMoreError` | End-of-list retry |
| `addressRequired` | No active delivery address |
| `cursor` / `hasMore` | Pagination |
| `isEmpty` | Finished first load, zero products, no error |

## State transitions (StoreCatalogStore)

```text
[Open] --no active address--> [AddressRequired]
[Open] --has address--> [InitialLoading]
[InitialLoading] --ok, items--> [Content]
[InitialLoading] --ok, empty, !hasMore--> [Empty]
[InitialLoading] --fail--> [InitialError]
[InitialError] --Retry--> [InitialLoading] (re-check address)
[AddressRequired] --user left / set address & re-enter--> [Open]
[Content] --NearEnd, hasMore, !inFlight--> [Content + LoadingMore]
[Content + LoadingMore] --ok--> [Content] (append)
[Content + LoadingMore] --fail--> [Content + LoadMoreError]
[Content + LoadMoreError] --RetryMore--> [Content + LoadingMore]
```

Leave screen → dispose Store; re-enter → full reload (no cache). Address change while on list: YAGNI live update; next entry uses new coords.

## Validation / mapping rules

- Skip items with blank `name`
- Price: promo decimal → regular decimal → int price → fallback string
- Image: null/blank → `imageUrl = null`; relative paths absolutized in mapper
- Dedupe on append by `id` (keep first)
- Adult-only items: include in POC (no filter)
