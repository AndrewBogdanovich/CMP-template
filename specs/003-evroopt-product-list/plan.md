# Implementation Plan: Evroopt Product List

**Branch**: `003-evroopt-product-list` | **Date**: 2026-12-01 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/003-evroopt-product-list/spec.md`

## Summary

POC screen that lists Evroopt products (photo, name, price) sourced from the public Yandex Eda Belarus retail web API (`eda.yandex.by`). Home gets a button that opens `:feature:catalog`; the Store loads root categories then pages products via category-cursor infinite scroll (no cache, no pull-to-refresh). Clean Architecture: domain port + Ktor impl in `:core:data`, Coil images, MVIKotlin Store.

## Technical Context

**Language/Version**: Kotlin 2.4.x (CMP); existing Swift iOS host unchanged  

**Primary Dependencies**: Compose Multiplatform + Material 3, MVIKotlin, Koin, Ktor Client, Navigation Compose, Coil 3 (on `:core:ui` and also declared on `:feature:catalog` for `AsyncImage`) — no new libraries  

**Storage**: N/A for catalog (in-memory only per FR-012)  

**Testing**: commonTest for mapper/pagination cursor rules; manual Android + iOS validation per [quickstart.md](./quickstart.md)  

**Target Platform**: Android (minSdk 24) + iOS 17+  

**Project Type**: Compose Multiplatform mobile app  

**Performance Goals**: First page of product cards under 10s on typical network (SC-001); subsequent category pages under 5s (SC-002); single in-flight load-more  

**Constraints**: Unofficial consumer API (POC); fixed Minsk delivery point for requests; no offline/cache; no search/detail/cart; YAGNI single-store (`evroopt`)  

**Scale/Scope**: 1 new screen + Home entry; ~1 domain entity + page result; 2 HTTP calls (category bootstrap + paged goods)

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Gate | Status | Notes |
|------|--------|-------|
| SDD artifacts exist (spec → plan) | PASS | This plan + research/data-model/contracts/quickstart |
| Clean Architecture boundaries | PASS | `:feature:catalog` → domain/ui only; Ktor DTOs/mappers in `:core:data` |
| Stack constraints | PASS | Ktor + Coil + MVIKotlin + Koin; no alternate HTTP/image stack |
| SOLID / one Store per screen | PASS | `CatalogStore` (+ existing `HomeStore` for entry Label) |
| YAGNI / KISS | PASS | Single store slug; category-cursor paging; no SQLDelight/DataStore |
| Human-readable / package | PASS | `com.pp.food.app` |

**Post-design re-check**: PASS — UI→Domain←Data preserved; unofficial API confined to data layer; presentation only sees domain `EvrooptProduct` / page results.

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
feature/catalog/                         # NEW :feature:catalog
├── build.gradle.kts
└── src/commonMain/kotlin/com/pp/food/app/feature/catalog/
    ├── di/CatalogModule.kt
    └── presentation/
        ├── CatalogScreen.kt
        ├── CatalogStore.kt
        └── CatalogViewModel.kt

feature/home/                            # UPDATE — Evroopt catalog button + Label
└── src/commonMain/kotlin/.../home/presentation/
    ├── HomeScreen.kt
    ├── HomeStore.kt
    └── HomeViewModel.kt

core/domain/src/commonMain/kotlin/com/pp/food/app/domain/catalog/
├── EvrooptProduct.kt
├── ProductListPage.kt
└── ProductRepository.kt

core/data/src/commonMain/kotlin/com/pp/food/app/data/catalog/
├── ProductRepositoryImpl.kt             # Ktor → Yandex Eda BY
├── YandexEdaRetailDtos.kt
└── YandexEdaRetailMapper.kt

composeApp/
├── navigation/AppNavHost.kt             # route catalog
├── di/KoinInit.kt                       # catalogModule
└── build.gradle.kts                     # depend on :feature:catalog

settings.gradle.kts                      # include :feature:catalog
core/data/.../di/DataModule.kt           # bind ProductRepository
```

**Structure Decision**: Extend existing multi-module CMP layout. New `:feature:catalog` owns the list UI; Home only navigates; networking stays in `:core:data` behind `ProductRepository`.

## Complexity Tracking

> No constitution violations requiring justification.
