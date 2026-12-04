# Quickstart / Validation: Local Recipe Catalog

**Feature**: `004-local-recipe-catalog` | **Date**: 2026-12-04

Manual end-to-end checks after implementation. Details: [data-model.md](./data-model.md), [contracts/](./contracts/).

## Prerequisites

- JDK for Gradle; Android emulator or device; Xcode Simulator for iOS
- Seed generated from `external_resources/recipes.xlsx` (run import script once before first run)
- **No network required** for recipe browse/detail after install

## Generate / refresh seed

```bash
# From repo root (exact flags locked at implement time)
python3 scripts/import_recipes_xlsx.py \
  --input external_resources/recipes.xlsx \
  --output core/data/src/commonMain/kotlin/com/pp/food/app/data/recipe/RecipesCatalogSeed.kt
```

After editing the xlsx later, re-run the same command (new `VERSION`) and rebuild the app.

## Build / run

```bash
./gradlew :composeApp:installDebug
# iOS — open iosApp in Xcode and Run (Simulator)
```

## Scenario A — First launch cards (P1)

1. Fresh install / clear app data.
2. Open **Home** → recipe cards appear (~120) with title, category, КБЖУ.
3. Address and Catalog buttons still work.
4. Kill app / relaunch → same count; **no duplicates**.

**Pass**: FR-001–002, FR-012–014, SC-001, SC-006.

## Scenario B — Category chips (P1)

1. On Home, «Все категории» is selected; all recipes visible.
2. Tap «завтраки» → only breakfast recipes; chip selected.
3. Tap «Все категории» → full list restored.
4. If a future empty category exists → empty list message; chips still work.

**Pass**: FR-004–006, SC-002.

## Scenario C — Recipe detail (P1)

1. Tap a card → detail shows title, category, nutrition, ingredients list, **numbered** steps.
2. Scroll long content without layout break.
3. Back → Home with the **same chip** still selected and list still filtered.
4. Confirm **no** recipe images on card or detail.

**Pass**: FR-007–011, FR-003, SC-003–005, SC-008.

## Scenario D — Seed version bump

1. Change xlsx (add/rename a recipe) → regenerate seed with new `VERSION` → reinstall/upgrade.
2. Launch → catalog reflects change; no duplicate rows for unchanged titles/categories.
3. Removed sheet rows disappear from the app list after sync.

**Pass**: FR-015; [recipe-catalog-seed.md](./contracts/recipe-catalog-seed.md).

## Scenario E — Seed failure / empty (edge)

1. Simulate failed seed (or empty DB) if test hook available → recipes block shows empty/error; address/catalog still usable.
2. Retry path (relaunch after fix) restores cards.

**Pass**: Edge case + FR-017.

## Automated (optional smoke)

```bash
./gradlew :core:data:testDebugUnitTest :feature:home:testDebugUnitTest :feature:recipes:testDebugUnitTest
```

Focus unit coverage: seeder version no-op, upsert/dedupe, delete removed keys, category filter, step ordering.
