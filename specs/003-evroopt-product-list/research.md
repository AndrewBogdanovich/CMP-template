# Research: Evroopt Product List

**Feature**: `003-evroopt-product-list` | **Date**: 2026-12-01

## R1 — Data source (consumer retail API vs partner Retail API)

**Decision**: Use the **unofficial consumer web API** on `https://eda.yandex.by` that powers `https://eda.yandex.by/retail/evroopt`.

**Rationale**:
- Official Yandex Retail/Vendor nomenclature APIs are partner pull/push integrations (OAuth, partner host) — not usable for a storefront read POC
- Consumer endpoints respond without account auth for catalog/goods (verified 2026-12-01)
- Spec explicitly accepts unofficial POC use

**Alternatives considered**:

| Option | Why rejected |
|--------|----------------|
| Official Retail `GET /nomenclature/composition` | Partner-facing; wrong direction; needs partner credentials |
| HTML scraping of `/retail/evroopt` | Fragile; catalog not SSR’d with product rows |
| Mobile `tc.mobile.yandex.net` retail paths | 404 / unauthorized in probes; web API sufficient |

**Legal note**: ToS/compliance out of scope for this POC per spec Assumptions; keep integration isolated in `:core:data` for easy removal.

## R2 — Concrete HTTP endpoints (verified)

Base host: `https://eda.yandex.by`  
Transport: existing shared Ktor `HttpClient` (absolute URLs, same as Photon).

### Bootstrap place (optional)

`GET /api/v2/catalog/{slug}` → place id, currency (`BYN` / `р.`), address.  
Useful for currency template; **not required** if we hardcode BYN display for POC.

### Category tree

`POST /api/v2/menu/goods`  
Body (minimal): `{ "slug": "evroopt" }`  
Optional: `latitude`, `longitude`  

**Response**: `payload.categories[]` with `id`, `uid`, `name`, `slug`, `parentId`, empty `items` at root (~497 categories for Evroopt).

### Products for categories (paged feed building block)

`POST /api/v2/menu/goods/get-categories`  
Body:

```json
{
  "slug": "evroopt",
  "latitude": 53.93302,
  "longitude": 27.472979,
  "categories": [
    { "id": 19280, "min_items_count": 1, "max_items_count": 30 }
  ]
}
```

**Response**: `categories[]` each with `items[]`:

| Field | Use |
|-------|-----|
| `id` / `public_id` / `uid` | Stable identity (prefer `public_id` or `uid` string) |
| `name` | Card title |
| `decimalPrice` (string) | Display price; fallback `price` int |
| `decimalPromoPrice` / `promoPrice` | Optional; POC may show promo if present else regular |
| `picture.url` | Image template with `{w}x{h}` placeholders |

Verified sample: category `19280` («Молоко и яйца») returns items with photos and BYN prices.

### Supporting (not primary for v1)

| Endpoint | Notes |
|----------|--------|
| `POST /eats/v1/retail-catalog/v1/shop` | Shop meta; needs `location.lat/lon`; no product list |
| `GET /api/v2/menu/goods/search/{slug}?text=` | Needs text length > 2; empty results in BY probe without extra session — **out of scope** (no search in v1) |
| `POST /eats/v1/products/v1/menu/products` | Returns **401 unauthorized** without session — skip |

## R3 — Infinite scroll strategy (simplest)

**Decision**: **Category-cursor pagination** over the root category list.

1. On first open: `POST /menu/goods` → ordered `rootCategoryIds`
2. Domain/page cursor = next index into that list
3. Load-more / first page: `POST /get-categories` for the next category id with `max_items_count` (e.g. 30)
4. Append returned items; advance cursor
5. Skip categories that return zero items (still advance cursor; optionally chain one more fetch in the same handler to avoid empty flickers — keep simple: show load-more until a non-empty page or end)
6. `hasMore = cursor < rootCategoryIds.size`
7. Only one in-flight load at a time

**Rationale**: Matches “simplest pagination” in the spec; API has no clean global product cursor; `get-categories` caps items per category (`max_items_count`); root list is stable enough for a POC session.

**Alternatives considered**:

| Option | Why rejected |
|--------|----------------|
| Offset into a single mega-list | No global list endpoint without auth |
| Search with dummy query | Spec non-goal; unreliable empty payloads |
| Expand via `menu/goods` + `category` field | Returns nested cats with items in one shot but uneven page sizes; heavier payloads — optional later optimization |

## R4 — Request location / headers

**Decision**: Fixed delivery point near the Evroopt shop from catalog: **lat `53.93302`, lon `27.472979`** (Minsk, Ильянская 4). Send as JSON body fields and/or `latitude` / `longitude` headers. Include `X-Device-Id` (stable POC string) and `x-platform: desktop` for parity with web client.

**Rationale**: Catalog/goods work without user GPS; avoids permission prompts for this POC; address feature remains separate.

## R5 — Images & price display

**Decision**:
- Coil 3 `AsyncImage`: declare `coil-compose` + `coil-network-ktor3` on `:feature:catalog` (`:core:ui` uses Coil as `implementation`, not exported `api`)
- Replace `{w}x{h}` in `picture.url` with e.g. `400x400` in the mapper
- Display price: `decimalPrice` + ` р.` (or currency from catalog if fetched); if missing → «Цена недоступна»
- Prefer promo `decimalPromoPrice` when non-null for the single shown price (POC: one price line)

## R6 — Module & navigation shape

**Decision**: New `:feature:catalog` with `CatalogStore` / thin ViewModel / Screen; domain `ProductRepository`; Home adds Intent/Label + button; `Routes.CATALOG` in `AppNavHost`.

**Rationale**: Matches addresses/home patterns; keeps Evroopt UI out of composeApp beyond route wiring.

## R7 — Persistence

**Decision**: None. Re-fetch categories + first page on each screen entry (spec edge case).

**Alternatives**: SQLDelight/DataStore cache — explicitly non-goal for POC.
