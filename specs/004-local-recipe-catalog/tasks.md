# Tasks: Local Recipe Catalog

**Input**: Design documents from `/specs/004-local-recipe-catalog/`

**Prerequisites**: plan.md (required), spec.md (required for user stories), research.md, data-model.md, contracts/

**Tests**: Not requested as TDD in spec; optional commonTest for seeder/filter noted in Polish only. Primary validation via [quickstart.md](./quickstart.md).

**Organization**: Tasks grouped by user story (all P1) for incremental delivery. Seed pipeline + schema are Foundational so Home can show data.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies on incomplete work)
- **[Story]**: US1 / US2 / US3 / US4 for story phases only
- Exact file paths included

## Path Conventions

CMP multi-module layout per plan.md (`feature/`, `core/`, `composeApp/`, `scripts/`).

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Wire `:feature:recipes` module and import-script placeholder

- [x] T001 Include `:feature:recipes` in `settings.gradle.kts`
- [x] T002 Create `:feature:recipes` module scaffold mirroring `:feature:home` in `feature/recipes/build.gradle.kts` (domain, ui, MVIKotlin, Koin, Compose)
- [x] T003 [P] Add package placeholders under `feature/recipes/src/commonMain/kotlin/com/pp/food/app/feature/recipes/` (`di/`, `presentation/detail/`)
- [x] T004 Register `projects.feature.recipes` in `composeApp/build.gradle.kts` commonMain dependencies
- [x] T005 [P] Create import script stub `scripts/import_recipes_xlsx.py` (CLI args `--input` / `--output` per contracts/recipe-catalog-seed.md; body can be TODO until T016)

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Domain models, SQLDelight schema, generated seed, repository + seeder, DI — required before any story UI

**⚠️ CRITICAL**: No user story work until this phase completes

- [x] T006 [P] Create `RecipeNutrition` in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/recipe/RecipeNutrition.kt` citing data-model.md `RecipeNutrition.kcal`, `protein`, `fat`, `carbs`
- [x] T007 [P] Create `Recipe` in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/recipe/Recipe.kt` citing data-model.md `Recipe.id`, `sourceKey`, `title`, `category`, `nutrition`, `sourcePage`
- [x] T008 [P] Create `RecipeIngredient` in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/recipe/RecipeIngredient.kt` citing data-model.md `RecipeIngredient.id`, `recipeId`, `position`, `text`
- [x] T009 [P] Create `RecipeStep` in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/recipe/RecipeStep.kt` citing data-model.md `RecipeStep.id`, `recipeId`, `position`, `text`
- [x] T010 [P] Create `RecipeDetail` in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/recipe/RecipeDetail.kt` citing data-model.md `RecipeDetail.recipe`, `ingredients`, `steps`
- [x] T011 Define `RecipeRepository` + `RecipeSeedFailed` in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/recipe/RecipeRepository.kt` per contracts/recipe-repository.md
- [x] T012 Add SQLDelight `recipe` table + queries in `core/data/src/commonMain/sqldelight/com/pp/food/app/data/db/Recipe.sq` matching data-model.md persistence (`source_key` UNIQUE, `title`, `category`, nullable `kcal`/`protein`/`fat`/`carbs`, `source_page`)
- [x] T013 [P] Add SQLDelight `recipe_ingredient` in `core/data/src/commonMain/sqldelight/com/pp/food/app/data/db/RecipeIngredient.sq` citing data-model.md `recipe_id`, `position`, `text` + FK CASCADE
- [x] T014 [P] Add SQLDelight `recipe_step` in `core/data/src/commonMain/sqldelight/com/pp/food/app/data/db/RecipeStep.sq` citing data-model.md `recipe_id`, `position`, `text` + FK CASCADE
- [x] T015 Verify/enable SQLite foreign keys on drivers if needed in `core/data/src/commonMain/kotlin/com/pp/food/app/data/db/` (and android/ios driver factories) per data-model.md
- [x] T016 Implement `scripts/import_recipes_xlsx.py` transforms per contracts/recipe-catalog-seed.md (`sourceKey` normalize, newline ingredients, numbered-step strip, nutrition parse, VERSION)
- [x] T017 Run importer to generate `core/data/src/commonMain/kotlin/com/pp/food/app/data/recipe/RecipesCatalogSeed.kt` from `external_resources/recipes.xlsx` (~120 recipes, seed `VERSION`)
- [x] T018 [P] Implement mappers SQL ↔ domain in `core/data/src/commonMain/kotlin/com/pp/food/app/data/recipe/RecipeMappers.kt`
- [x] T019 Implement `RecipeCatalogSeeder` (version compare via `meta` key `recipes_catalog_version`, transactional upsert by `source_key`, replace children, delete missing keys) in `core/data/src/commonMain/kotlin/com/pp/food/app/data/recipe/RecipeCatalogSeeder.kt` per research.md R2 and contracts/recipe-catalog-seed.md
- [x] T020 Implement `RecipeRepositoryImpl` (`ensureSeeded`, `observeRecipes`, `observeCategories`, `getDetail`) in `core/data/src/commonMain/kotlin/com/pp/food/app/data/recipe/RecipeRepositoryImpl.kt` per contracts/recipe-repository.md
- [x] T021 Bind `RecipeRepository` + seeder in `core/data/src/commonMain/kotlin/com/pp/food/app/data/di/DataModule.kt`

**Checkpoint**: Domain + DB + seed + repository ready; stories can start

---

## Phase 3: User Story 1 — Browse recipe cards on Home (Priority: P1) 🎯 MVP

**Goal**: Home shows scrollable recipe cards (title, category, nutrition) from local catalog; address/catalog entry points remain

**Independent Test**: Seeded catalog → Home shows multiple cards with title/category/КБЖУ; address + catalog buttons still work (spec US1 / quickstart A)

### Implementation for User Story 1

- [x] T022 [US1] Extend `HomeStore` / `HomeViewModel` in `feature/home/src/commonMain/kotlin/com/pp/food/app/feature/home/presentation/` to call `RecipeRepository.ensureSeeded()`, observe `observeRecipes(null)`, expose list state citing data-model.md `Recipe.title`, `category`, `nutrition` (`RecipeNutrition.kcal`/`protein`/`fat`/`carbs`)
- [x] T023 [US1] Update `HomeScreen` in `feature/home/src/commonMain/kotlin/com/pp/food/app/feature/home/presentation/HomeScreen.kt` with scrollable recipe cards (no images) while keeping address + catalog controls per FR-017
- [x] T024 [US1] Format nutrition on cards with safe fallback («—») when `RecipeNutrition` fields are null per data-model.md / FR-002 in `HomeScreen.kt` (or small UI helper in same package)
- [x] T025 [US1] Show recipes empty/error block when seed failed or list empty without breaking address/catalog in `HomeStore` / `HomeScreen.kt`

**Checkpoint**: US1 MVP — cards visible on Home offline after seed

---

## Phase 4: User Story 2 — Filter recipes by category chips (Priority: P1)

**Goal**: Chips above the list; default «Все категории»; selecting a category filters cards

**Independent Test**: Default All → all recipes; tap «завтраки» → only breakfast; tap All → full list (spec US2 / quickstart B)

### Implementation for User Story 2

- [x] T026 [US2] Extend `HomeStore` with `RecipeListFilter` (All vs Category) and `SelectCategory` Intent; observe `observeCategories()` + filtered `observeRecipes(category)` in `feature/home/.../HomeStore.kt` citing data-model.md `RecipeListFilter` / `Recipe.category`
- [x] T027 [US2] Add horizontal category chips UI («Все категории» + distinct categories) above the recipe list in `feature/home/.../HomeScreen.kt` per contracts/navigation.md Home display contract
- [x] T028 [US2] Default selected chip = All on first show; empty filter result shows empty-state (chips remain) in `HomeStore` / `HomeScreen.kt`

**Checkpoint**: US1 + US2 — filterable Home recipe list

---

## Phase 5: User Story 3 — Open recipe detail (Priority: P1)

**Goal**: Tap card → detail with ingredients + numbered steps; back keeps chip selection

**Independent Test**: Open any card → title/category/nutrition/ingredients/numbered steps → back with same chip (spec US3 / quickstart C)

### Implementation for User Story 3

- [x] T029 [P] [US3] Create `RecipesModule` Koin module in `feature/recipes/src/commonMain/kotlin/com/pp/food/app/feature/recipes/di/RecipesModule.kt`
- [x] T030 [US3] Register `recipesModule` in `composeApp/src/commonMain/kotlin/com/pp/food/app/di/KoinInit.kt` (or existing initKoin entry)
- [x] T031 [P] [US3] Implement `RecipeDetailStore` + `RecipeDetailViewModel` loading `getDetail(id)` in `feature/recipes/src/commonMain/kotlin/com/pp/food/app/feature/recipes/presentation/detail/` citing data-model.md `RecipeDetail.recipe`, `ingredients` (`RecipeIngredient.text`/`position`), `steps` (`RecipeStep.text`/`position`)
- [x] T032 [US3] Implement `RecipeDetailScreen` (scrollable; ingredients list; steps shown as `position + 1`; nutrition; **no** images) in `feature/recipes/.../presentation/detail/RecipeDetailScreen.kt`
- [x] T033 [US3] Add `Routes.RECIPE_DETAIL` + composable `recipeDetail/{recipeId}` in `composeApp/src/commonMain/kotlin/com/pp/food/app/navigation/AppNavHost.kt` per contracts/navigation.md
- [x] T034 [US3] Add `HomeStore.Label.OpenRecipe(id)` + card tap → navigate; wire Label collector in `HomeStore` / `HomeScreen` / `AppNavHost.kt`
- [x] T035 [US3] Confirm back pop retains Home chip filter via ViewModel on back stack (no DataStore) per FR-011; fix scoping if filter resets

**Checkpoint**: Full browse → filter → detail → back flow

---

## Phase 6: User Story 4 — Seed catalog from spreadsheet source (Priority: P1)

**Goal**: Versioned seed on launch; no duplicates on relaunch; new VERSION syncs additions/changes/removals; failure is recoverable on Home

**Independent Test**: Fresh install populates ~120 recipes; relaunch same VERSION no dupes; bump VERSION after xlsx change → catalog updates (spec US4 / quickstart A + D)

### Implementation for User Story 4

- [x] T036 [US4] Ensure app startup/Home bootstrap always invokes `ensureSeeded()` once before/with first observe in `HomeStore` or `DataModule` startup hook (idempotent)
- [x] T037 [US4] Verify same-`VERSION` relaunch is a no-op (no duplicate `source_key`) — add focused commonTest or manual checklist note covering contracts/recipe-repository.md + research.md R2 in `core/data/src/commonTest/` (preferred) or document in quickstart run log
- [x] T038 [US4] Verify new seed `VERSION` upserts changed rows, inserts new, deletes removed `source_key`s via seeder path in `RecipeCatalogSeeder.kt` (manual or test using a tiny fixture seed)
- [x] T039 [US4] Surface `RecipeSeedFailed` on Home recipes block with recoverable messaging in `feature/home/.../HomeStore.kt` / `HomeScreen.kt` without blocking address/catalog
- [x] T040 [US4] Document regenerate command in script `--help` / short comment at top of `scripts/import_recipes_xlsx.py` matching quickstart.md

**Checkpoint**: Seed lifecycle complete and operable when xlsx is updated

---

## Phase 7: Polish & Cross-Cutting Concerns

**Purpose**: Cross-story validation and cleanup

- [x] T041 [P] Run through [quickstart.md](./quickstart.md) scenarios A–E on Android
- [x] T042 [P] Smoke the same Home → chip → detail → back flow on iOS Simulator
- [x] T043 Confirm no recipe image UI slipped into cards/detail (FR-003 / SC-008)
- [x] T044 [P] Optional: unit tests for category filter + step ordering in `core/data/src/commonTest/` and/or home store tests if harness already exists
- [x] T045 Code cleanup: dead placeholders, naming consistency under `com.pp.food.app.domain.recipe` / `data.recipe` / `feature.recipes`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies
- **Foundational (Phase 2)**: Depends on Setup — **BLOCKS** all user stories
- **US1 (Phase 3)**: After Foundational — MVP cards
- **US2 (Phase 4)**: After US1 (extends Home list UI/state) — can start UI chips in parallel with care on same files
- **US3 (Phase 5)**: After Foundational for detail module; needs US1 for card tap entry (US2 optional but preferred for FR-011 check)
- **US4 (Phase 6)**: Seeder exists in Foundational; this phase hardens versioning/failure UX — can overlap late US1 empty states
- **Polish (Phase 7)**: After desired stories complete

### User Story Dependencies

- **US1**: After Phase 2 only
- **US2**: Builds on US1 Home list (same files)
- **US3**: Needs US1 cards for entry; filter preservation best validated after US2
- **US4**: Mostly validates/extends Foundational seeder + Home error UX

### Parallel Opportunities

- Phase 1: T003, T005 in parallel after module gradle exists
- Phase 2: T006–T010, T013–T014, T018 in parallel; T016 before T017; T019 before/with T020
- Phase 5: T029, T031 in parallel before screen/nav wiring
- Phase 7: T041 / T042 / T044 in parallel

### Parallel Example: Foundational domain models

```bash
Task: "T006 Create RecipeNutrition ..."
Task: "T007 Create Recipe ..."
Task: "T008 Create RecipeIngredient ..."
Task: "T009 Create RecipeStep ..."
Task: "T010 Create RecipeDetail ..."
```

### Parallel Example: User Story 3

```bash
Task: "T029 Create RecipesModule ..."
Task: "T031 Implement RecipeDetailStore + ViewModel ..."
# then T032 screen, T033–T035 nav wiring sequentially
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Phase 1 Setup  
2. Phase 2 Foundational (seed + repo)  
3. Phase 3 US1 — cards on Home  
4. **STOP and VALIDATE** quickstart Scenario A  

### Incremental Delivery

1. Setup + Foundational → data ready  
2. US1 → cards on Home (MVP)  
3. US2 → chips filter  
4. US3 → detail + nav  
5. US4 → harden seed versioning / failure UX  
6. Polish → Android + iOS quickstart  

### Suggested MVP scope

**US1 only** (after Foundational): offline recipe cards on Home with nutrition. Chips, detail, and seed-hardening follow immediately after.

---

## Notes

- [P] = different files, no incomplete-task dependency  
- Do not parse xlsx at runtime — only via `scripts/import_recipes_xlsx.py`  
- Cite data-model.md fields in implementing tasks; do not invent extra schema columns for future tags/media  
- Primary acceptance: [quickstart.md](./quickstart.md)  
- Next step after tasks: `/speckit-implement`
