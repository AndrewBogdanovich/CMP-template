# Tasks: Evroopt Product List

**Input**: Design documents from `/specs/003-evroopt-product-list/`

**Prerequisites**: plan.md (required), spec.md (required for user stories), research.md, data-model.md, contracts/

**Tests**: Not requested as TDD in spec; plan allows optional commonTest for mapper/cursor — Polish only. Primary validation via [quickstart.md](./quickstart.md).

**Organization**: Tasks grouped by user story for incremental delivery (P1 → P2 → P3).

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies on incomplete work)
- **[Story]**: US1 / US2 / US3 for story phases only
- Exact file paths included

## Path Conventions

CMP multi-module layout per plan.md (`feature/catalog/`, `core/domain`, `core/data`, `composeApp/`).

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Wire new `:feature:catalog` module into the Gradle graph

- [x] T001 Include `:feature:catalog` in `settings.gradle.kts`
- [x] T002 Create `:feature:catalog` module scaffold mirroring `:feature:home` in `feature/catalog/build.gradle.kts` (deps: `core.domain`, `core.ui`, Compose Material3, MVIKotlin, Koin, lifecycle ViewModel; Coil `compose` + `network-ktor3` declared on the feature module — `:core:ui` keeps Coil as `implementation`, not transitive `api`)
- [x] T003 [P] Add package dirs under `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/` (`di/`, `presentation/`)
- [x] T004 Register `projects.feature.catalog` in `composeApp/build.gradle.kts` commonMain dependencies

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Domain models + `ProductRepository` Ktor impl — required before any catalog UI

**⚠️ CRITICAL**: No user story work until this phase completes

- [x] T005 [P] Create `EvrooptProduct` in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/catalog/EvrooptProduct.kt` citing data-model.md `EvrooptProduct.id`, `name`, `priceLabel`, `imageUrl`
- [x] T006 [P] Create `ProductListCursor` + `ProductListPage` in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/catalog/ProductListPage.kt` citing data-model.md `ProductListCursor.categoryIndex`, `ProductListCursor.rootCategoryIds`, `ProductListPage.products`, `nextCursor`, `hasMore`
- [x] T007 Define `ProductRepository` (`loadFirstPage` / `loadNextPage`) in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/catalog/ProductRepository.kt` per contracts/product-repository.md
- [x] T008 [P] Add Yandex Eda retail DTOs in `core/data/src/commonMain/kotlin/com/pp/food/app/data/catalog/YandexEdaRetailDtos.kt` per contracts/yandex-eda-retail-api.md (`slug` requests; category `id`/`items`; item `name`/`decimalPrice`/`picture.url`)
- [x] T009 [P] Implement `YandexEdaRetailMapper` in `core/data/src/commonMain/kotlin/com/pp/food/app/data/catalog/YandexEdaRetailMapper.kt`: map items → `EvrooptProduct` citing data-model.md `EvrooptProduct.id`/`name`/`priceLabel`/`imageUrl` (skip blank `name`; `{w}x{h}` → `400x400`; price fallback «Цена недоступна»)
- [x] T010 Implement `ProductRepositoryImpl` in `core/data/src/commonMain/kotlin/com/pp/food/app/data/catalog/ProductRepositoryImpl.kt`: `POST https://eda.yandex.by/api/v2/menu/goods` bootstrap + `POST .../menu/goods/get-categories` category-cursor paging; constants from contracts/product-repository.md (slug `evroopt`, lat/lon, `max_items_count=30`); auto-skip empty categories (bounded) per contracts/product-repository.md
- [x] T011 Bind `ProductRepository` → `ProductRepositoryImpl` in `core/data/src/commonMain/kotlin/com/pp/food/app/data/di/DataModule.kt` (inject shared `HttpClient`)

**Checkpoint**: Domain + remote catalog repository ready; stories can start

---

## Phase 3: User Story 1 — Open Evroopt catalog from Home (Priority: P1) 🎯 MVP

**Goal**: Home button → Catalog screen → loading → first page of product cards (photo, name, price)

**Independent Test**: From Home tap Евроопт → see loading then ≥1 card with name + price + image/placeholder (spec US1 / quickstart Scenario A)

### Implementation for User Story 1

- [x] T012 [P] [US1] Create `CatalogModule` Koin module (StoreFactory + ViewModel) in `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/di/CatalogModule.kt`
- [x] T013 [US1] Register `catalogModule` in `composeApp/src/commonMain/kotlin/com/pp/food/app/di/KoinInit.kt`
- [x] T014 [US1] Add `Routes.CATALOG` + composable in `composeApp/src/commonMain/kotlin/com/pp/food/app/navigation/AppNavHost.kt` per contracts/navigation.md; wire Home → catalog navigate
- [x] T015 [US1] Extend `HomeStore` / `HomeViewModel` / `HomeScreen` in `feature/home/src/commonMain/kotlin/com/pp/food/app/feature/home/presentation/` with Intent + Label `OpenCatalog` and «Евроопт» button (keep existing address entry)
- [x] T016 [P] [US1] Implement `CatalogStore` + thin `CatalogViewModel` in `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/`: on init/`Retry` call `ProductRepository.loadFirstPage()`; state fields per data-model.md UI state (`products`, `isInitialLoading`, `initialError`, `isEmpty`, `cursor`/`hasMore`); named intent handlers only
- [x] T017 [US1] Implement `CatalogScreen` in `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/CatalogScreen.kt`: loading / empty / content LazyColumn; product card shows Coil image (or placeholder), `EvrooptProduct.name`, `EvrooptProduct.priceLabel` citing data-model.md; collect Labels if any
- [x] T018 [US1] Wire NavHost: Home Label `OpenCatalog` → `navigate(catalog)`; Catalog back pops to Home per contracts/navigation.md in `composeApp/src/commonMain/kotlin/com/pp/food/app/navigation/AppNavHost.kt`

**Checkpoint**: US1 MVP — open catalog and see first product page

---

## Phase 4: User Story 2 — Load more products while scrolling (Priority: P2)

**Goal**: Scroll near end → load next category page → append cards; single in-flight; end of list stops; load-more failure keeps list + retry

**Independent Test**: Scroll to bottom with multi-category catalog → more products append; fail load-more → list remains + retry (spec US2 / quickstart B, D)

### Implementation for User Story 2

- [x] T019 [US2] Extend `CatalogStore` in `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/CatalogStore.kt` with `LoadMore` / `RetryLoadMore` intents calling `ProductRepository.loadNextPage(cursor)`; append with dedupe by `EvrooptProduct.id` (data-model.md); one in-flight; set `isLoadingMore` / `loadMoreError` / update `hasMore`
- [x] T020 [US2] Extend `CatalogScreen` LazyColumn to trigger `LoadMore` near end when `hasMore && !isLoadingMore`; show bottom loading indicator; show load-more retry control on `loadMoreError` in `feature/catalog/.../presentation/CatalogScreen.kt`

**Checkpoint**: US1 + US2 — infinite scroll works

---

## Phase 5: User Story 3 — Recover from first-load failure (Priority: P3)

**Goal**: First-load failure shows error + Retry; retry reloads first page

**Independent Test**: Open catalog offline → error + Retry; restore network → Retry → cards (spec US3 / quickstart C)

### Implementation for User Story 3

- [x] T021 [US3] Ensure `CatalogStore` maps `loadFirstPage` failures to `initialError` (not empty content) and `Retry` clears error → reloads in `feature/catalog/.../presentation/CatalogStore.kt`
- [x] T022 [US3] Implement full-screen / centered error UI with Retry button on `CatalogScreen` when `initialError` set in `feature/catalog/.../presentation/CatalogScreen.kt`

**Checkpoint**: All three stories independently functional

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Validation and small hardening across stories

- [x] T023 [P] Add commonTest for mapper price/image/`name` skip rules in `core/data/src/commonTest/kotlin/com/pp/food/app/data/catalog/YandexEdaRetailMapperTest.kt` (optional if time)
- [x] T024 [P] Add commonTest for category-cursor `hasMore` / index advance in `core/data/src/commonTest/kotlin/.../ProductRepositoryPagingTest.kt` or pure cursor helper test (optional if time)
- [x] T025 Run [quickstart.md](./quickstart.md) scenarios A–E on Android; smoke iOS
- [x] T026 Confirm no catalog persistence (FR-012) and no pull-to-refresh UI (FR-013); Executor handlers remain named (constitution)

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies
- **Foundational (Phase 2)**: Depends on Setup — **BLOCKS** all user stories
- **US1 (Phase 3)**: Depends on Foundational
- **US2 (Phase 4)**: Depends on US1 CatalogStore/Screen existing (extends same files)
- **US3 (Phase 5)**: Depends on US1 initial-load path (same Store/Screen)
- **Polish (Phase 6)**: After desired stories

### User Story Dependencies

- **US1 (P1)**: After Foundational — MVP
- **US2 (P2)**: After US1 UI shell (extends Store/Screen)
- **US3 (P3)**: After US1 error surface (can overlap late US1; logically after first-load path exists)

### Parallel Opportunities

- T003 with T004 after T001–T002
- T005 / T006 / T008 / T009 in parallel once T007 interface shape known (T007 before T010)
- T012 parallel with T015 early; T016 parallel with Nav wiring prep
- T023 / T024 polish tests in parallel

---

## Parallel Example: Foundational

```bash
# After ProductRepository interface (T007):
Task: "Create EvrooptProduct.kt citing data-model fields"
Task: "Create ProductListPage.kt / ProductListCursor citing data-model fields"
Task: "Add YandexEdaRetailDtos.kt"
Task: "Implement YandexEdaRetailMapper.kt"
# Then:
Task: "Implement ProductRepositoryImpl.kt"
Task: "Bind in DataModule.kt"
```

## Parallel Example: User Story 1

```bash
Task: "Create CatalogModule.kt"
Task: "Extend HomeStore/HomeScreen OpenCatalog"
# Then sequential: KoinInit → AppNavHost routes → CatalogStore → CatalogScreen → wire Labels
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Phase 1 Setup  
2. Phase 2 Foundational  
3. Phase 3 US1  
4. **STOP** — validate quickstart Scenario A  

### Incremental Delivery

1. US1 → demo list  
2. US2 → infinite scroll  
3. US3 → resilient first-load  
4. Polish / quickstart A–E  

---

## Notes

- [P] = different files, no incomplete-task dependency
- No TDD suite required by spec; optional tests in Polish
- Cite data-model.md field constraints in implementing tasks rather than duplicating rules
- Unofficial API confined to `:core:data` per research.md
