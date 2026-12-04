# Contract: Navigation (Catalog)

## Routes

| Route id | Screen | Module | Args |
|----------|--------|--------|------|
| `home` | HomeScreen | `:feature:home` | — |
| `addressList` / `addressPicker` | (existing) | `:feature:addresses` | — |
| `catalog` | CatalogHomeScreen | `:feature:catalog` | — |
| `catalog/{slug}` | StoreCatalogScreen | `:feature:catalog` | `slug`: `evroopt` \| `evroopt_super` |

Start destination: `home` (unchanged).

Suggested constants:

```text
Routes.CATALOG = "catalog"
Routes.STORE_CATALOG = "catalog/{slug}"
// navigate: "catalog/evroopt" | "catalog/evroopt_super"
```

## Transitions

| From | Trigger | To | Stack behavior |
|------|---------|-----|----------------|
| Home | Tap Catalog entry | `catalog` | push |
| Catalog home | Tap Евроопт card | `catalog/evroopt` | push |
| Catalog home | Tap Евроопт Супер card | `catalog/evroopt_super` | push |
| Store catalog | System/back | `catalog` | pop |
| Catalog home | System/back | `home` | pop |
| Invalid `slug` | Open `catalog/{slug}` | pop or error; do not call API | — |

No product-detail nested routes in this POC.

## Labels / side effects

| Store | Label | Nav / UI action |
|-------|-------|-----------------|
| `HomeStore` | `OpenCatalog` | navigate `catalog` |
| `HomeStore` | `OpenAddressList` | (existing) |
| `CatalogHomeStore` | `OpenStore(slug)` | navigate `catalog/{slug}` |
| `StoreCatalogStore` | (none required for nav) | inline error / address-required UI |
| `StoreCatalogStore` | optional `OpenAddresses` | only if product wants deep-link; default: back + Home address entry (YAGNI) |

## Home entry

- Keep existing address controls
- Catalog control opens **catalog home** (store cards), not a single store list
- Label copy may be «Каталог» / «Магазины» rather than only «Евроопт»
