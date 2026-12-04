# Tasks: Catalog (Evroopt + Evroopt Super)

**Input**: Design documents from `/specs/003-evroopt-product-list/`

**Prerequisites**: plan.md (required), spec.md (required for user stories), research.md, data-model.md, contracts/

**Tests**: Not requested as TDD in spec; optional commonTest for mapper/slug only in Polish. Primary validation via [quickstart.md](./quickstart.md).

**Organization**: Tasks grouped by user story (US1–US5). Module `:feature:catalog` already exists from the single-store POC — this list expands it (store cards, second slug, active address). Marked paths match plan.md.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies on incomplete work)
- **[Story]**: US1–US5 for story phases only
- Exact file paths included

## Path Conventions

CMP multi-module layout per plan.md (`feature/catalog/`, `core/domain`, `core/data`, `composeApp/`).

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Restructure catalog presentation packages for home vs store screens

- [x] T001 Create presentation package dirs `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/home/` and `.../presentation/store/`
- [x] T002 [P] Move existing POC files into `presentation/store/` as starting points: rename `CatalogScreen.kt` → `StoreCatalogScreen.kt`, `CatalogStore.kt` → `StoreCatalogStore.kt`, `CatalogViewModel.kt` → `StoreCatalogViewModel.kt` under `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/store/` (update package declarations; leave behavior wired in later story tasks)

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Domain place/product types + parameterized repository — required before any story UI

**⚠️ CRITICAL**: No user story work until this phase completes

- [x] T003 [P] Add `RetailPlaceSlug` in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/catalog/RetailPlaceSlug.kt` citing data-model.md `RetailPlaceSlug` values `evroopt` / `evroopt_super`
- [x] T004 [P] Add `CatalogStoreCard` in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/catalog/CatalogStoreCard.kt` citing data-model.md `CatalogStoreCard.slug`, `CatalogStoreCard.title`, `CatalogStoreCard.imageUrl`
- [x] T005 [P] Rename/migrate `EvrooptProduct` → `CatalogProduct` in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/catalog/CatalogProduct.kt` citing data-model.md `CatalogProduct.id`, `CatalogProduct.name`, `CatalogProduct.priceLabel`, `CatalogProduct.imageUrl`; update all call sites
- [x] T006 Update `ProductListPage` / `ProductListCursor` in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/catalog/ProductListPage.kt` to use `CatalogProduct` citing data-model.md `ProductListPage.products`, `ProductListPage.nextCursor`, `ProductListPage.hasMore`, `ProductListCursor.categoryIndex`, `ProductListCursor.rootCategoryIds`
- [x] T007 Change `ProductRepository` in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/catalog/ProductRepository.kt` to `loadFirstPage(slug, location)` / `loadNextPage(slug, location, cursor)` per contracts/product-repository.md (`RetailPlaceSlug` + `GeoPoint`)
- [x] T008 Update `YandexEdaRetailMapper` in `core/data/src/commonMain/kotlin/com/pp/food/app/data/catalog/YandexEdaRetailMapper.kt` to emit `CatalogProduct` citing data-model.md `CatalogProduct.id`/`name`/`priceLabel`/`imageUrl` (skip blank name; `{w}x{h}` → `400x400`; absolutize relative image URIs; price fallback «Цена недоступна»)
- [x] T009 Refactor `ProductRepositoryImpl` in `core/data/src/commonMain/kotlin/com/pp/food/app/data/catalog/ProductRepositoryImpl.kt`: accept `slug` + `GeoPoint`; remove hardcoded `PLACE_SLUG` / fixed lat/lon; keep category-cursor paging + bounded empty-category skip; host/page size per contracts/product-repository.md and contracts/yandex-eda-retail-api.md
- [x] T010 Confirm `ProductRepository` binding still valid in `core/data/src/commonMain/kotlin/com/pp/food/app/data/di/DataModule.kt` after signature change

**Checkpoint**: Domain + repository take slug + location; stories can start

---

## Phase 3: User Story 1 — Browse store cards on Catalog home (Priority: P1) 🎯 MVP

**Goal**: Home → Catalog home with Евроопт + Евроопт Супер cards; tap opens `catalog/{slug}`

**Independent Test**: Open Catalog from Home → see both cards → tap each → land on that store’s route (spec US1 / quickstart Scenario A)

### Implementation for User Story 1

- [x] T011 [P] [US1] Add fixed card list helper (or constants) for two `CatalogStoreCard` entries (`evroopt` / `evroopt_super`) citing data-model.md `CatalogStoreCard.slug`/`title`/`imageUrl` in `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/home/CatalogStores.kt` (or equivalent)
- [x] T012 [P] [US1] Implement `CatalogHomeStore` + thin `CatalogHomeViewModel` in `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/home/`: state exposes `cards`; Intent/Label `OpenStore(slug)` with named handlers only
- [x] T013 [US1] Implement `CatalogHomeScreen` in `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/home/CatalogHomeScreen.kt`: show store cards (title + image/placeholder); tap emits `OpenStore`
- [x] T014 [US1] Update `CatalogModule` in `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/di/CatalogModule.kt` to register CatalogHome + StoreCatalog factories/ViewModels
- [x] T015 [US1] Update routes in `composeApp/src/commonMain/kotlin/com/pp/food/app/navigation/AppNavHost.kt` per contracts/navigation.md: `catalog` → CatalogHome; `catalog/{slug}` → StoreCatalog; validate slug ∈ `{evroopt, evroopt_super}`
- [x] T016 [US1] Point Home `OpenCatalog` navigation to `catalog` (home), not a product list; adjust Home button label if needed in `feature/home/src/commonMain/kotlin/com/pp/food/app/feature/home/presentation/HomeScreen.kt` (and Store/Label if copy changes)
- [x] T017 [US1] Wire CatalogHome Label `OpenStore(slug)` → `navigate("catalog/$slug")` in `composeApp/src/commonMain/kotlin/com/pp/food/app/navigation/AppNavHost.kt`; back from store pops to catalog home

**Checkpoint**: US1 — store cards navigate to per-store routes (product content may still be stub/loading until US2/US3)

---

## Phase 4: User Story 2 — Product list uses active delivery address (Priority: P1)

**Goal**: Store list uses active address coords; no active address → AddressRequired (no silent hardcoded location)

**Independent Test**: With address → list fetch uses coords; without address → address-required UI (spec US2 / quickstart B, C)

### Implementation for User Story 2

- [x] T018 [US2] Inject `DeliveryAddressRepository` into `StoreCatalogStore` in `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/store/StoreCatalogStore.kt`; on open resolve `observeActive()` → `GeoPoint` or set `addressRequired` per data-model.md UI state `addressRequired`
- [x] T019 [US2] Gate all `ProductRepository` calls so they only run when location is present; pass that `GeoPoint` into `loadFirstPage`/`loadNextPage` (never invent lat/lon in data layer)
- [x] T020 [US2] Show address-required UI in `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/store/StoreCatalogScreen.kt` with clear message + back affordance (no fake empty product grid)
- [x] T021 [US2] On `Retry` / re-enter, re-check active address before fetch so a newly saved address unblocks the list

**Checkpoint**: US2 — address required vs address-aware requests

---

## Phase 5: User Story 3 — Browse products for the selected store (Priority: P1)

**Goal**: Selected store’s first page shows product cards (image, name, price) for that slug + location

**Independent Test**: Active address → open Евроопт and Евроопт Супер → each shows products for its slug (spec US3 / quickstart B)

### Implementation for User Story 3

- [x] T022 [US3] Parameterize `StoreCatalogStore` with `RetailPlaceSlug` (from nav arg) in `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/store/StoreCatalogStore.kt`; init/`Retry` call `loadFirstPage(slug, location)`; state fields per data-model.md (`products`, `isInitialLoading`, `initialError`, `isEmpty`, `cursor`/`hasMore`)
- [x] T023 [US3] Update `StoreCatalogViewModel` / Koin factory in `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/store/StoreCatalogViewModel.kt` and `.../di/CatalogModule.kt` to accept slug from navigation
- [x] T024 [US3] Finish `StoreCatalogScreen` in `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/store/StoreCatalogScreen.kt`: loading / empty / content LazyColumn; cards show Coil image (or placeholder), `CatalogProduct.name`, `CatalogProduct.priceLabel` citing data-model.md; optional top bar title from store card
- [x] T025 [US3] Ensure AppNavHost passes parsed `slug` into StoreCatalog ViewModel/Store in `composeApp/src/commonMain/kotlin/com/pp/food/app/navigation/AppNavHost.kt`

**Checkpoint**: US3 — first page of products per store with address

---

## Phase 6: User Story 4 — Load more products while scrolling (Priority: P2)

**Goal**: Near end → next page for same slug + location; single in-flight; end stops; load-more failure keeps list + retry

**Independent Test**: Scroll multi-page list → append; fail load-more → list remains + retry (spec US4 / quickstart D, F)

### Implementation for User Story 4

- [x] T026 [US4] Ensure `StoreCatalogStore` `LoadMore` / `RetryLoadMore` call `loadNextPage(slug, location, cursor)` in `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/store/StoreCatalogStore.kt`; append with dedupe by `CatalogProduct.id` (data-model.md); one in-flight; `isLoadingMore` / `loadMoreError` / `hasMore`
- [x] T027 [US4] Wire LazyColumn near-end → `LoadMore` and footer loading / retry UI in `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/store/StoreCatalogScreen.kt`

**Checkpoint**: US4 — infinite scroll per store

---

## Phase 7: User Story 5 — Recover from first-load failure (Priority: P3)

**Goal**: First-page failure → error + retry; retry re-checks address then reloads

**Independent Test**: Airplane mode → open store → error + Retry → recover (spec US5 / quickstart E)

### Implementation for User Story 5

- [x] T028 [US5] Confirm `initialError` + Retry path in `StoreCatalogStore` / `StoreCatalogScreen` under `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/store/` shows explicit error (not empty list) and Retry re-runs address check + `loadFirstPage`
- [x] T029 [US5] Keep already-loaded products visible on load-more failure (no overwrite) — verify in same Store/Screen files

**Checkpoint**: US5 — recoverable first-load and load-more errors

---

## Phase 8: Polish & Cross-Cutting Concerns

**Purpose**: Cleanup after multi-store expansion

- [x] T030 Remove leftover single-store POC names/imports (`EvrooptProduct`, old `CatalogStore` paths) across `feature/catalog/`, `core/domain/`, `core/data/`
- [x] T031 [P] Optional commonTest for mapper price/image + slug parsing under `core/data/src/commonTest/` and/or `feature/catalog/src/commonTest/` if cheap
- [x] T032 Run [quickstart.md](./quickstart.md) scenarios A–G on Android; smoke A–B on iOS (SC-006)
- [x] T033 [P] Align Home catalog button copy with «Каталог» / stores entry if still labeled only «Евроопт» in `feature/home/.../HomeScreen.kt`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: Start immediately (restructure existing module)
- **Foundational (Phase 2)**: Depends on Setup — **BLOCKS** all user stories
- **US1 (Phase 3)**: After Foundational — store cards + routes (MVP shell)
- **US2 (Phase 4)**: After Foundational; practically after US1 route to store screen exists
- **US3 (Phase 5)**: After US2 address gating (otherwise products would need hardcoded coords — forbidden)
- **US4 (Phase 6)**: After US3 first-page content
- **US5 (Phase 7)**: Can overlap late US3; finalize after US3/US4 error paths exist
- **Polish (Phase 8)**: After desired stories complete

### User Story Dependencies

| Story | Depends on | Independently testable when |
|-------|------------|------------------------------|
| US1 store cards | Phase 2 | Cards + navigation work (store screen may show loading/address gate) |
| US2 address | Phase 2 + store screen shell | AddressRequired vs coords-gated fetch |
| US3 products | US2 | First page cards for both slugs |
| US4 load more | US3 | Scroll append / retry more |
| US5 first-load error | US3 | Error + Retry without needing infinite scroll |

### Parallel Opportunities

- T003 / T004 / T005 in Phase 2 can proceed in parallel after T001–T002
- T011 / T012 in US1 can proceed in parallel
- T031 / T033 in Polish can proceed in parallel

### Parallel Example: Foundational domain types

```bash
Task: "Add RetailPlaceSlug in core/domain/.../RetailPlaceSlug.kt"
Task: "Add CatalogStoreCard in core/domain/.../CatalogStoreCard.kt"
Task: "Rename EvrooptProduct → CatalogProduct in core/domain/.../CatalogProduct.kt"
```

### Parallel Example: User Story 1

```bash
Task: "Add CatalogStores constants in .../presentation/home/CatalogStores.kt"
Task: "Implement CatalogHomeStore + ViewModel in .../presentation/home/"
```

---

## Implementation Strategy

### MVP First (US1 + US2 + US3)

1. Phase 1 Setup + Phase 2 Foundational
2. US1 store cards + routes
3. US2 address gating
4. US3 first product page per store
5. **STOP and VALIDATE** quickstart A–C

### Incremental Delivery

1. Add US4 infinite scroll → quickstart D/F
2. Harden US5 error/retry → quickstart E
3. Polish + Android/iOS smoke

### Suggested MVP scope

**US1 + US2 + US3** (store picker, address-aware fetch, first page for both Evroopt brands). US4/US5 polish the browse loop.

---

## Notes

- [P] = different files, no incomplete-task dependency
- Do not reintroduce hardcoded Minsk lat/lon in `ProductRepositoryImpl`
- Invalid nav slug: fail closed (pop/error), no HTTP
- Commit after each task or logical group when asked
- Existing checked-off POC tasks are superseded by this expansion list — start from T001 unchecked
