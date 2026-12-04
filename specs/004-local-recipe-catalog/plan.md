# Implementation Plan: Local Recipe Catalog

**Branch**: `004-local-recipe-catalog` | **Date**: 2026-12-04 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/004-local-recipe-catalog/spec.md`

## Summary

Add an offline local recipe catalog to Food App, seeded from `external_resources/recipes.xlsx` via a generated in-app catalog payload (not runtime Excel parsing). Home gains category filter chips (default «Все категории») and recipe cards with nutrition; tapping a card opens a detail screen with ingredients and numbered steps. Persistence uses SQLDelight with normalized `recipe` / `ingredient` / `step` tables and versioned upsert re-seed. Architecture: domain contracts + data seeder/repository; list UI in `:feature:home`; detail in new `:feature:recipes`.

## Technical Context

**Language/Version**: Kotlin 2.4.x (CMP), existing Swift iOS host  

**Primary Dependencies**: Compose Multiplatform, Material 3, MVIKotlin, Koin, SQLDelight, Navigation Compose, kotlinx.serialization (seed JSON decode); **no** Excel/runtime spreadsheet library; **no** new map/network libs for this feature  

**Storage**: SQLDelight tables `recipe`, `recipe_ingredient`, `recipe_step`; catalog version in existing `meta` (`recipes_catalog_version`)  

**Testing**: commonTest for seed upsert/dedupe, category filter, step/ingredient ordering; manual Android + iOS validation per [quickstart.md](./quickstart.md)  

**Target Platform**: Android (minSdk 24) + iOS 17+  

**Project Type**: Compose Multiplatform mobile app  

**Performance Goals**: After first seed, Home cards visible &lt; 3s (SC-001); chip filter updates &lt; 1s for ~120 rows (SC-002); seed is local-only (no network)  

**Constraints**: No recipe images; no search/favorites/CMS; xlsx is authoring source only — app consumes generated seed; re-import when source version changes; keep address + store-catalog Home entry points  

**Scale/Scope**: ~120 recipes / 6 categories initially; 1 updated Home surface + 1 detail screen; 1 new feature module + domain/data wiring + import script  

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Gate | Status | Notes |
|------|--------|-------|
| SDD artifacts exist (spec → plan) | PASS | This plan + research/data-model/contracts/quickstart |
| Clean Architecture boundaries | PASS | Home/recipes features → domain/ui only; SQLDelight + seed in `:core:data` |
| Stack constraints | PASS | SQLDelight / Koin / MVIKotlin / Navigation; no alternate DB |
| SOLID / one Store per screen | PASS | HomeStore (list+chips), RecipeDetailStore (detail) |
| YAGNI / KISS | PASS | No unused null columns for future media/tags; extensibility via normalized tables + documented extension points |
| Human-readable / package | PASS | `com.pp.food.app` |

**Post-design re-check**: PASS — UI→Domain←Data preserved; generated seed stays in data; no Compose/SQL types in domain; Home does not import `:core:data` or `:feature:recipes` internals beyond nav callback.

## Project Structure

### Documentation (this feature)

```text
specs/004-local-recipe-catalog/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   ├── navigation.md
│   ├── recipe-repository.md
│   └── recipe-catalog-seed.md
└── tasks.md             # /speckit-tasks — not created here
```

### Source Code (repository root)

```text
scripts/
└── import_recipes_xlsx.py          # NEW — xlsx → generated seed Kotlin/JSON payload

external_resources/
└── recipes.xlsx                    # Authoring source (not shipped as runtime Excel)

core/domain/src/commonMain/kotlin/com/pp/food/app/domain/recipe/
├── Recipe.kt                       # list card model + nutrition
├── RecipeDetail.kt                 # detail = recipe + ingredients + steps
├── RecipeIngredient.kt
├── RecipeStep.kt
├── RecipeNutrition.kt
└── RecipeRepository.kt

core/data/
├── src/commonMain/sqldelight/.../db/
│   ├── Recipe.sq                   # NEW
│   ├── RecipeIngredient.sq         # NEW
│   ├── RecipeStep.sq               # NEW
│   └── Meta.sq                     # EXISTING — catalog version key
└── src/commonMain/kotlin/.../data/recipe/
    ├── RecipesCatalogSeed.kt       # GENERATED — version + payload
    ├── RecipeCatalogSeeder.kt      # version check + transactional upsert
    ├── RecipeRepositoryImpl.kt
    └── RecipeMappers.kt

feature/home/                       # UPDATE — chips + recipe cards
└── src/commonMain/kotlin/.../home/presentation/
    ├── HomeScreen.kt
    ├── HomeStore.kt
    └── HomeViewModel.kt

feature/recipes/                    # NEW :feature:recipes — detail only
├── build.gradle.kts
└── src/commonMain/kotlin/com/pp/food/app/feature/recipes/
    ├── di/RecipesModule.kt
    └── presentation/detail/
        ├── RecipeDetailScreen.kt
        ├── RecipeDetailStore.kt
        └── RecipeDetailViewModel.kt

composeApp/
└── src/commonMain/.../navigation/AppNavHost.kt   # route recipeDetail/{id}

settings.gradle.kts                 # include :feature:recipes
```

**Structure Decision**: Keep recipe **list** on Home (per spec) via `RecipeRepository` in domain; isolate **detail** in `:feature:recipes`. Authoring stays in xlsx; runtime seed is generated Kotlin payload in `:core:data` so both Android and iOS load offline without Compose Resources in the data module.

## Complexity Tracking

> No constitution violations requiring justification.
