# Contract: Yandex Eda retail consumer API (Catalog POC)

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
| `latitude` / `longitude` | **Active delivery address** coordinates (required by app policy) |

## Supported place slugs

| Slug | Display |
|------|---------|
| `evroopt` | Евроопт |
| `evroopt_super` | Евроопт Супер |

Do **not** use `evroopt-super` (API returns notFound).

## Optional: place metadata for cards

`GET /api/v2/catalog/{slug}`

**200**: `payload.foundPlace.place` with `id`, `name`, `slug`, `picture.uri` (may be relative `/images/.../{w}x{h}.png`).

Cards may use static titles/images instead of this call (YAGNI).

## 1. List root categories

`POST /api/v2/menu/goods`

```json
{
  "slug": "evroopt",
  "latitude": 53.9,
  "longitude": 27.56
}
```

Same shape for `"slug": "evroopt_super"`.

**200**: `{ "payload": { "categories": [ { "id": 44008, "uid": "44008", "name": "...", "slug": "...", "parentId": null, "items": [] }, ... ] } }`

Use `id` list order as pagination order. Category counts differ per slug.

## 2. Products for categories

`POST /api/v2/menu/goods/get-categories`

```json
{
  "slug": "evroopt_super",
  "latitude": 53.9,
  "longitude": 27.56,
  "categories": [
    {
      "id": 44008,
      "min_items_count": 1,
      "max_items_count": 30
    }
  ]
}
```

**Constraints** (from API parse errors):
- `categories` length ≥ 1
- each element: `id` ≥ 1, `min_items_count` ≥ 1, `max_items_count` required

**200**:

```json
{
  "categories": [
    {
      "id": 44008,
      "name": "Скидки и акции",
      "items": [
        {
          "id": 123,
          "public_id": "...",
          "uid": "...",
          "name": "...",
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

- Image: replace `{w}x{h}` → `400x400`; absolutize relative URIs if present
- Price label: prefer `decimalPromoPrice` if present else `decimalPrice`; suffix ` р.`
- Ignore option groups / adult flags for v1 card

## Failure modes

| Condition | App behavior |
|-----------|----------------|
| Network / timeout / non-2xx | Store error + retry |
| Empty `categories` on bootstrap | Empty state |
| Empty `items` for a category | Advance cursor (skip) |
| Schema drift / missing fields | Lenient JSON (`ignoreUnknownKeys`); drop bad items |
| Unknown slug | Fail before HTTP |

## Out of scope endpoints

- `/eats/v1/products/v1/menu/products` (401)
- Goods search (no search UI)
- Live multi-brand shop discovery / layout constructor
- Cart / checkout / auth
