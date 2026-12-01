# Contract: Navigation (Evroopt Product List)

## Routes

| Route id | Screen | Module |
|----------|--------|--------|
| `home` | HomeScreen | `:feature:home` |
| `addressList` / `addressPicker` | (existing) | `:feature:addresses` |
| `catalog` | CatalogScreen | `:feature:catalog` |

Start destination: `home` (unchanged).

## Transitions

| From | Trigger | To | Stack behavior |
|------|---------|-----|----------------|
| Home | Tap Evroopt catalog button | `catalog` | push |
| Catalog | System/back | `home` | pop |

No nested routes in this POC (no product detail).

## Labels / side effects

| Store | Label | Nav / UI action |
|-------|-------|-----------------|
| `HomeStore` | `OpenCatalog` | navigate `catalog` |
| `HomeStore` | `OpenAddressList` | (existing) navigate `addressList` |
| `CatalogStore` | (none required for nav) | — |
| `CatalogStore` | optional `ShowMessage` | snackbar if needed; prefer inline error UI |

## Home entry

- Keep existing address controls
- Add a second primary control labeled for Evroopt catalog (e.g. «Евроопт») that emits `OpenCatalog`
