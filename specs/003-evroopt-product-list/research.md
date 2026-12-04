# Research: Catalog (Evroopt + Evroopt Super)

**Feature**: `003-evroopt-product-list` | **Date**: 2026-12-04

## R1 — Data source (consumer retail API vs partner Retail API)

**Decision**: Keep the **unofficial consumer web API** on `https://eda.yandex.by` that powers `/retail/{slug}`.

**Rationale**:
- Official Yandex Retail nomenclature APIs are partner pull/push (OAuth, partner host) — not usable for a storefront read POC
- Consumer endpoints still respond without account auth for catalog/goods (re-verified 2026-12-04 for both slugs)
- Spec still accepts unofficial POC use

**Alternatives considered**: Official Retail API (rejected — partner-only); HTML scraping (fragile); mobile `tc.mobile.yandex.net` (unauthorized in earlier probes).

## R2 — Place slugs for the two stores

**Decision**: Fixed catalog of two places:

| Display name | Slug | Verified place id (sample) |
|--------------|------|----------------------------|
| Евроопт | `evroopt` | `2323178` |
| Евроопт Супер | `evroopt_super` | `3236003` |

**Verification (2026-12-04)**:
- `GET /api/v2/catalog/evroopt` → Евроопт
- `GET /api/v2/catalog/evroopt_super` → Евроопт Супер
- `GET /api/v2/catalog/evroopt-super` → **notFound** (hyphen slug is wrong)
- Both slugs return root categories via `POST /api/v2/menu/goods` and items via `POST /api/v2/menu/goods/get-categories`

**Rationale**: Matches user ask; YAGNI — no live “shops near me” discovery feed. Card metadata (name, image URI template) can be hardcoded from these catalog responses or static assets.

**Alternatives considered**: Discover places dynamically from layout/constructor APIs (rejected for POC scope); use hyphenated slug (broken).

## R3 — Concrete HTTP endpoints

Base host: `https://eda.yandex.by`  
Transport: shared Ktor `HttpClient`.

### Category tree

`POST /api/v2/menu/goods`  
Body: `{ "slug": "<place>", "latitude": <lat>, "longitude": <lon> }`

### Products for categories

`POST /api/v2/menu/goods/get-categories`  
Body includes same `slug` + coords + `categories: [{ id, min_items_count, max_items_count }]`.

Item fields unchanged: `public_id`/`uid`/`id`, `name`, `decimalPrice`, `decimalPromoPrice`, `picture.url` with `{w}x{h}`.

Optional: `GET /api/v2/catalog/{slug}` for place name/logo — useful for card decoration; not required if cards are static.

## R4 — Infinite scroll strategy

**Decision**: Keep **category-cursor pagination** per store session (unchanged algorithm from v1).

1. `loadFirstPage(slug, location)` → bootstrap root category ids for that slug+coords
2. Cursor = index into that list (+ snapshot of ids)
3. `get-categories` for next category; append; skip empties inside repository with a small bound
4. `hasMore = cursor < rootCategoryIds.size`
5. One in-flight load at a time; cursor scoped to the open store screen

**Rationale**: Still the simplest paging the API supports; each store has its own category tree (e.g. ~493 vs ~562 roots in Minsk probe).

## R5 — Request location from active delivery address

**Decision**: Read **active** `DeliveryAddress` via `DeliveryAddressRepository.observeActive()` (or one-shot before fetch). Pass `latitude`/`longitude` into goods requests as JSON body fields and matching headers. **Do not** fall back to the old hardcoded Minsk POC point (`53.93302`, `27.472979`) when address is missing.

**Rationale**: Spec FR-004/FR-005; addresses feature already stores coords; catalog must not invent a location.

**Missing address UX**: `StoreCatalogStore` enters `AddressRequired` state; no `ProductRepository` call until address exists. Retry / re-enter after user sets address on Home.

**Note**: Goods endpoints may still return a category tree even for far-away coordinates (Moscow probe still returned categories). Address is still required for product truthfulness and future zone filtering; do not treat “API returned cats” as permission to skip address.

**Alternatives considered**: Keep hardcoded coords (rejected by expansion); geocode display line again in catalog (redundant — coords already on entity); resolve placeId via shop endpoint then nomenclature (heavier, partner-shaped).

## R6 — Images & price display

**Decision**: Unchanged from v1 — Coil `AsyncImage`; substitute `{w}x{h}` → `400x400`; prefer promo decimal price else regular; fallback «Цена недоступна». Absolute image URLs: if API returns relative `/images/...`, prefix with CDN/host known from catalog payloads (mapper responsibility).

## R7 — Module & navigation shape

**Decision**:
- Route `catalog` → Catalog home (store cards)
- Route `catalog/{slug}` → Store product list (`slug` = `evroopt` | `evroopt_super`)
- Home button opens `catalog` (not a product list)
- Two Stores: `CatalogHomeStore` (static/local card list; optional future refresh) + `StoreCatalogStore(slug)`
- Rename domain `EvrooptProduct` → `CatalogProduct` (or keep type name with broader meaning — prefer rename for clarity)

**Rationale**: Matches addresses/home patterns; nav args keep product Store dumb about “which card was tapped”.

## R8 — Persistence

**Decision**: None for catalog. Re-fetch categories + first page on each store-screen entry. Address persistence remains in addresses feature.

## R9 — Multi-store repository API

**Decision**: Parameterize existing port:

```kotlin
suspend fun loadFirstPage(slug: RetailPlaceSlug, location: GeoPoint): ProductListPage
suspend fun loadNextPage(slug: RetailPlaceSlug, location: GeoPoint, cursor: ProductListCursor): ProductListPage
```

Pass `location` on every page load so a mid-session address change cannot silently reuse wrong coords if Store reloads; Store captures location at session start for cursor consistency (if address changes mid-list, next entry reloads — YAGNI for live mid-scroll address switch).

**Alternatives considered**: Separate `EvrooptRepository` + `EvrooptSuperRepository` (duplication); embed slug only in cursor (harder first page); global singleton “current place” in data layer (hidden state — avoid).
