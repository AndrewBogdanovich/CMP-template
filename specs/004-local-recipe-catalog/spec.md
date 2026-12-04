# Feature Specification: Local Recipe Catalog

**Feature Branch**: `004-local-recipe-catalog`

**Created**: 2026-12-04

**Status**: Draft

**Input**: Add a local recipe catalog seeded from `external_resources/recipes.xlsx` (~120 recipes). Show recipe cards on Home with category filter chips (default “Все категории”) and nutrition on each card. Opening a card shows detail: category, nutrition, ingredients, and numbered cooking steps. No images. Source spreadsheet will be updated over time and re-imported into the app’s recipe store when requested. Data model should stay extensible for future growth. Android + iOS.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Browse recipe cards on Home (Priority: P1)

A guest user opens Home and sees a scrollable list of recipe cards from the local recipe catalog. Each card shows the recipe title, category, and nutrition summary (kcal, protein, fat, carbs per 100 g). Existing Home actions (delivery addresses, catalog) remain available and are not replaced by the recipe list.

**Why this priority**: Without a visible list of recipes on Home, the catalog has no entry point.

**Independent Test**: Launch the app with a seeded catalog → Home shows multiple recipe cards with title, category, and nutrition; address/catalog entry points still work.

**Acceptance Scenarios**:

1. **Given** the recipe catalog has been seeded, **When** the user opens Home, **Then** they see a scrollable list of recipe cards.
2. **Given** recipe cards are shown, **When** the user inspects a card, **Then** it shows title, category, and nutrition values for kcal, protein, fat, and carbs (per 100 g).
3. **Given** Home is shown, **When** the user uses existing address or store-catalog controls, **Then** those flows still work as before.
4. **Given** the catalog is empty after a failed seed, **When** Home loads, **Then** the user sees a clear empty/error state for recipes (not a blank silent area), without breaking the rest of Home.

---

### User Story 2 - Filter recipes by category chips (Priority: P1)

Above the recipe list, the user sees category chips. One chip is **«Все категории»** and is selected by default. Additional chips match the categories present in the catalog (e.g. завтраки, мясные блюда, рыбные блюда, салаты, перекусы, десерты). Selecting a category chip filters the list to that category; selecting «Все категории» shows the full list again.

**Why this priority**: Category filtering is required for usable browsing of ~100+ recipes on a small screen.

**Independent Test**: On Home, confirm «Все категории» is selected and all recipes show; tap «завтраки» → only breakfast recipes; tap «Все категории» → full list again.

**Acceptance Scenarios**:

1. **Given** Home with recipes is shown, **When** the screen first appears, **Then** the «Все категории» chip is selected and recipes from all categories are listed.
2. **Given** «Все категории» is selected, **When** the user taps a specific category chip, **Then** only recipes in that category remain visible and that chip becomes selected.
3. **Given** a category chip is selected, **When** the user taps «Все категории», **Then** the full recipe list is restored.
4. **Given** a selected category has no matching recipes, **When** the filter is applied, **Then** an empty-state message is shown for the list (chips remain usable).

---

### User Story 3 - Open recipe detail (Priority: P1)

Tapping a recipe card opens a detail screen with the recipe title, category, nutrition (kcal / protein / fat / carbs per 100 g), a list of ingredients, and an ordered, numbered list of cooking steps. The user can navigate back to Home with the previous filter selection preserved.

**Why this priority**: Detail content (ingredients + steps) is the primary value of opening a recipe.

**Independent Test**: Tap any card → see title, category, nutrition, ingredients, and numbered steps → back returns to Home with the same category chip still selected.

**Acceptance Scenarios**:

1. **Given** a recipe card is visible, **When** the user taps it, **Then** a detail screen opens for that recipe.
2. **Given** the detail screen is open, **When** the user views content, **Then** they see title, category, nutrition (kcal, protein, fat, carbs per 100 g), ingredients, and cooking steps.
3. **Given** cooking steps are shown, **When** the user reads them, **Then** steps appear as an ordered numbered sequence (1, 2, 3, …), not as one undifferentiated paragraph.
4. **Given** the detail screen is open, **When** the user navigates back, **Then** they return to Home with the previously selected category chip still active and the list still filtered accordingly.

---

### User Story 4 - Seed catalog from the spreadsheet source (Priority: P1)

On first launch (or when a newer catalog source version is installed), the app loads recipes from the maintained spreadsheet-based catalog source into the local recipe store so Home can show them offline. Re-import must not leave duplicate recipes for the same logical items. When the spreadsheet is later updated outside the app, a new app build / data refresh will re-seed from that source.

**Why this priority**: Without reliable local seed, Home and detail have no data.

**Independent Test**: Fresh install → Home shows the expected ~120 recipes and six categories; re-launch does not duplicate recipes; after a source update in a new build, the catalog reflects additions/changes without duplicate rows for unchanged recipes.

**Acceptance Scenarios**:

1. **Given** a fresh install with a valid catalog source, **When** the app starts, **Then** the local recipe store is populated and Home can list recipes without a network call.
2. **Given** the catalog was already seeded, **When** the user restarts the app with the same source version, **Then** recipes are not duplicated.
3. **Given** a newer catalog source version is shipped, **When** the app starts, **Then** the local store is updated to match the new source (additions/changes applied) without leaving duplicate entries for the same recipes.

---

### Edge Cases

- Seed failure or corrupt source: Home shows a recoverable recipe empty/error state; other Home actions still work.
- Recipe with missing optional fields: show available fields; do not crash; use a safe fallback for missing nutrition labels if needed.
- Very long ingredient lines or many steps: detail screen scrolls; layout remains usable.
- Category name casing/spacing differences in source: treat consistently for chips and filtering.
- Rapid chip switching: list always matches the currently selected chip; no stale mixed results.
- Opening detail for a recipe that was filtered out after returning: back still restores prior chip + list.
- Empty category after filter: empty state, not error.
- No recipe images: cards and detail MUST NOT require or show recipe photos in v1.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Home MUST show a scrollable list of recipe cards from the local recipe catalog when recipes are available.
- **FR-002**: Each recipe card MUST display title, category, and nutrition summary: kcal, protein, fat, and carbs (per 100 g).
- **FR-003**: Recipe cards and detail MUST NOT require or display recipe images in this version.
- **FR-004**: Home MUST show category filter chips above the recipe list, including a «Все категории» chip that is selected by default.
- **FR-005**: Category chips MUST include every distinct category present in the seeded catalog (in addition to «Все категории»).
- **FR-006**: Selecting a category chip MUST filter the visible recipe list to that category; selecting «Все категории» MUST show all recipes.
- **FR-007**: Tapping a recipe card MUST open a detail screen for that recipe.
- **FR-008**: The detail screen MUST show title, category, nutrition (kcal, protein, fat, carbs per 100 g), ingredients, and cooking steps.
- **FR-009**: Cooking steps on the detail screen MUST be presented as an ordered numbered list (step 1, 2, 3, …).
- **FR-010**: Ingredients on the detail screen MUST be presented as a readable list (one ingredient entry per line/item from the source).
- **FR-011**: Navigating back from detail MUST return to Home and preserve the selected category chip and filtered list.
- **FR-012**: The system MUST seed the local recipe store from the project’s maintained spreadsheet catalog source (`external_resources/recipes.xlsx` or an equivalent derived catalog artifact produced from it).
- **FR-013**: Seeding MUST work without network access for browsing after seed completes.
- **FR-014**: Re-launch with the same source version MUST NOT create duplicate recipes.
- **FR-015**: When a newer catalog source version is provided in the app, the local store MUST update to reflect the new content without duplicate logical recipes.
- **FR-016**: The recipe data model MUST be structured for future extension (e.g. tags, cook time, servings, media, normalized ingredient quantities, favorites, links to store products) without requiring a from-scratch redesign of core recipe identity — even though those capabilities are out of scope for v1 UI.
- **FR-017**: Existing Home entry points for delivery addresses and the store catalog MUST remain available.
- **FR-018**: The feature MUST NOT include search, favorites, ratings, user-edited recipes, remote live sync/CMS, PDF image extraction, or linking ingredients to store products in v1.
- **FR-019**: The recipe browse and detail experience MUST be available on both Android and iOS.

### Key Entities

- **Recipe**: A cookable dish in the local catalog (stable identity, title, category, nutrition per 100 g, source metadata such as original page reference).
- **RecipeCategory**: A named grouping used for chips and filtering (e.g. завтраки, салаты); plus the virtual «Все категории» selection in the UI.
- **RecipeIngredient**: One ingredient line/item belonging to a recipe (as imported from the source text lines).
- **RecipeStep**: One ordered cooking instruction belonging to a recipe (1-based position + instruction text).
- **RecipeNutrition**: kcal, protein, fat, carbs values associated with a recipe (per 100 g in the current source).
- **CatalogSourceVersion**: Identifier for the spreadsheet-derived catalog payload used to decide whether re-seed/update is needed.
- **RecipeListFilter**: Current chip selection (all categories vs a specific category).

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: On a fresh install with a valid catalog source, a user can open Home and see recipe cards (without needing network) in under 3 seconds after the first successful seed completes.
- **SC-002**: With the full seeded catalog (~120 recipes), switching category chips updates the visible list to the correct subset in under 1 second.
- **SC-003**: 100% of opened recipe details in test runs show numbered cooking steps in order and a non-empty ingredients list when the source provides them.
- **SC-004**: 100% of recipe cards in a successful load show title, category, and all four nutrition fields (or an explicit safe fallback if a value is missing in source).
- **SC-005**: After returning from detail, the previously selected category chip remains selected in 100% of test runs.
- **SC-006**: Re-launching the app with the same catalog source version does not increase the recipe count (no duplicates).
- **SC-007**: The same Home list → filter → detail → back flow is demonstrable on Android and iOS.
- **SC-008**: Users never see recipe photos required for this feature in v1 (cards/detail work fully without images).

## Assumptions

- Authoritative content for v1 comes from `external_resources/recipes.xlsx` (sheet with category, title, ingredients, steps, nutrition, source_page); when that file is updated, a new derived catalog payload / app data refresh will be prepared (agent-assisted) rather than an in-app remote CMS.
- Current source has six categories and about 120 recipes; counts may grow as the spreadsheet is extended.
- Ingredients in the spreadsheet are multiline text; v1 stores/presents them as discrete lines/items, not fully normalized name/qty/unit entities (schema remains open to that later).
- Steps in the spreadsheet are already numbered text; v1 stores/presents them as ordered `RecipeStep` entries.
- Nutrition values in the source are per 100 g and are shown as such on cards and detail.
- No recipe images in v1; PDF companion file is out of scope as a media source.
- Guest users only; no accounts, favorites, or personalization.
- Existing Home address and store-catalog navigation remain; recipe list is an additional Home section, not a replacement of those flows.
- Platforms: Android and iOS.
- Offline browsing after seed is in scope; live network updates of recipes are out of scope for v1.
