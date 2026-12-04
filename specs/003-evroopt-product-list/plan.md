# Implementation Plan: Catalog (Evroopt + Evroopt Super)

**Branch**: `003-evroopt-product-list` | **Date**: 2026-12-04 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/003-evroopt-product-list/spec.md` + expansion: two stores, store cards, active delivery address → Yandex goods.

## Summary

Expand `:feature:catalog` from a single hardcoded Evroopt product list into a two-step flow: **Catalog home** (cards for Евроопт + Евроопт Супер) → **Store product list** (infinite scroll). Product HTTP calls use the user’s **active delivery address** lat/lon and the selected place slug (`evroopt` | `evroopt_super`) against `eda.yandex.by`. No address → address-required UI (no silent fallback coords). Clean Architecture unchanged: domain ports + Ktor in `:core:data`, MVIKotlin Stores, Coil images.

## Technical Context

**Language/Version**: Kotlin 2.4.x (CMP); existing Swift iOS host unchanged  

**Primary Dependencies**: Compose Multiplatform + Material 3, MVIKotlin, Koin, Ktor Client, Navigation Compose, Coil 3 — no new libraries  

**Storage**: N/A for catalog (in-memory only). Reuses SQLDelight-backed `DeliveryAddressRepository` from addresses feature for active location only.  

**Testing**: commonTest for mapper / slug / cursor rules; manual Android + iOS per [quickstart.md](./quickstart.md)  

**Target Platform**: Android (minSdk 24) + iOS 17+  

**Project Type**: Compose Multiplatform mobile app  

**Performance Goals**: First page under 10s (SC-001); subsequent pages under 5s (SC-002); single in-flight load-more  

**Constraints**: Unofficial consumer API (POC); two fixed store slugs only; address required for product fetch; no offline/cache; no search/detail/cart; no dynamic multi-brand discovery  

**Scale/Scope**: Catalog home screen + per-store product list; Home entry → catalog home; domain place + product + page; repository parameterized by slug + GeoPoint

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Gate | Status | Notes |
|------|--------|-------|
| SDD artifacts exist (spec → plan) | PASS | Updated spec + this plan + research/data-model/contracts/quickstart |
| Clean Architecture boundaries | PASS | `:feature:catalog` → domain/ui only; Ktor DTOs/mappers in `:core:data`; address via domain `DeliveryAddressRepository` |
| Stack constraints | PASS | Ktor + Coil + MVIKotlin + Koin; no alternate HTTP/image stack |
| SOLID / one Store per screen | PASS | `CatalogHomeStore` + `StoreCatalogStore` (rename from single `CatalogStore`); Home keeps entry Label |
| YAGNI / KISS | PASS | Fixed two-store list (not live shop discovery); reuse category-cursor paging; no new persistence |
| Human-readable / package | PASS | `com.pp.food.app` |

**Post-design re-check**: PASS — UI→Domain←Data preserved; unofficial API confined to data; presentation sees domain products/places only; address coords never hardcoded in feature UI.

## Project Structure

### Documentation (this feature)

```text
specs/003-evroopt-product-list/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   ├── navigation.md
│   ├── product-repository.md
│   └── yandex-eda-retail-api.md
└── tasks.md             # /speckit-tasks — not created here
```

### Source Code (repository root)

```text
feature/catalog/
└── src/commonMain/kotlin/com/pp/food/app/feature/catalog/
    ├── di/CatalogModule.kt
    └── presentation/
        ├── home/
        │   ├── CatalogHomeScreen.kt      # store cards
        │   ├── CatalogHomeStore.kt
        │   └── CatalogHomeViewModel.kt
        └── store/
            ├── StoreCatalogScreen.kt     # product list (was CatalogScreen)
            ├── StoreCatalogStore.kt      # was CatalogStore; takes slug
            └── StoreCatalogViewModel.kt

feature/home/                             # UPDATE — entry opens catalog home
└── .../home/presentation/Home*.kt

core/domain/.../catalog/
├── CatalogStoreCard.kt                   # NEW — display model for cards
├── RetailPlaceSlug.kt                    # NEW — evroopt / evroopt_super
├── CatalogProduct.kt                     # rename from EvrooptProduct (or keep alias)
├── ProductListPage.kt / ProductListCursor.kt
└── ProductRepository.kt                  # loadFirstPage(slug, location) / loadNextPage(...)

core/domain/.../address/
└── DeliveryAddressRepository.kt          # EXISTING — observeActive()

core/data/.../catalog/
├── ProductRepositoryImpl.kt              # slug + lat/lon params; drop hardcoded constants
├── YandexEdaRetailDtos.kt
└── YandexEdaRetailMapper.kt

composeApp/navigation/AppNavHost.kt       # catalog + catalog/{slug}
```

**Structure Decision**: Keep `:feature:catalog` as one module with two presentation packages (home + store). Parameterize `ProductRepository` instead of duplicating repositories per brand. Inject `DeliveryAddressRepository` into `StoreCatalogStore` (domain-only dependency) to resolve active coords before calling `ProductRepository`.

## Complexity Tracking

> No constitution violations requiring justification.
