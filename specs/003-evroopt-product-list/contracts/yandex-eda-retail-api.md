# Contract: Yandex Eda retail consumer API (Evroopt POC)

**Host**: `https://eda.yandex.by`  
**Auth**: none for these reads (unofficial; may break)  
**Transport**: shared Ktor `HttpClient`

## Common headers (recommended)

| Header | Value |
|--------|--------|
| `Accept` | `application/json` |
| `Content-Type` | `application/json` |
| `x-platform` | `desktop` |
| `X-Device-Id` | stable POC id (e.g. `food-app-poc-1`) |
| `latitude` / `longitude` | `53.93302` / `27.472979` (optional but recommended) |

## 1. List root categories

`POST /api/v2/menu/goods`

```json
{
  "slug": "evroopt",
  "latitude": 53.93302,
  "longitude": 27.472979
}
```

**200**: `{ "payload": { "categories": [ { "id": 19280, "uid": "19280", "name": "...", "slug": "...", "parentId": null, "items": [] }, ... ] } }`

Use `id` list order as pagination order.

## 2. Products for categories

`POST /api/v2/menu/goods/get-categories`

```json
{
  "slug": "evroopt",
  "latitude": 53.93302,
  "longitude": 27.472979,
  "categories": [
    {
      "id": 19280,
      "min_items_count": 1,
      "max_items_count": 30
    }
  ]
}
```

**Constraints** (from API parse errors):
- `categories` length ≥ 1
- each element is an object with `id` ≥ 1, `min_items_count` ≥ 1, `max_items_count` required

**200**:

```json
{
  "categories": [
    {
      "id": 19280,
      "name": "Молоко и яйца",
      "items": [
        {
          "id": 123,
          "public_id": "...",
          "uid": "...",
          "name": "Яйца ...",
          "price": 4,
          "decimalPrice": "4.15",
          "promoPrice": null,
          "decimalPromoPrice": null,
          "picture": {
            "url": "https://avatars.mds.yandex.net/.../{w}x{h}",
            "scale": "aspect_fill"
          },
          "available": true
        }
      ]
    }
  ]
}
```

## Mapping notes

- Image: replace `{w}x{h}` → `400x400`
- Price label: prefer `decimalPromoPrice` if present else `decimalPrice`; suffix ` р.`
- Ignore option groups / adult flags for v1 card

## Failure modes

| Condition | App behavior |
|-----------|----------------|
| Network / timeout / non-2xx | Store error + retry |
| Empty `categories` on bootstrap | Empty state |
| Empty `items` for a category | Advance cursor (skip) |
| Schema drift / missing fields | Lenient JSON (`ignoreUnknownKeys`); drop bad items |

## Out of scope endpoints

- `/eats/v1/products/v1/menu/products` (401)
- Goods search (no search UI)
- Cart / checkout / auth
