# Research: Local Recipe Catalog

**Feature**: `004-local-recipe-catalog` | **Date**: 2026-12-04

## R1 — Runtime source format (xlsx vs generated seed)

**Decision**: Treat `external_resources/recipes.xlsx` as the **authoring** source only. At import time (dev/agent script), convert it to a generated in-app payload (`RecipesCatalogSeed` with `VERSION` + serializable catalog). The app never parses `.xlsx` at runtime.

**Rationale**:
- No Excel library in the CMP stack; adding POI/Apache-style parsers is heavy and poor on iOS/native
- Matches FR-012 (“xlsx or equivalent derived artifact”) and the workflow “update xlsx → ask agent to re-import”
- Stable offline seed on Android + iOS without Compose Resources in `:core:data` (Compose UI forbidden in data)

**Alternatives considered**:
| Option | Why rejected |
|--------|----------------|
| Ship xlsx + parse in app | Extra native deps; fragile; constitution-unfriendly bulk |
| Compose Multiplatform Resources JSON in data | Pulls Compose into `:core:data` |
| Assets only on Android + iOS bundle copy | Dual platform glue; easy to drift |
| Hand-written SQL INSERTs | Harder upserts/versioning; painful diffs |

**Import script responsibilities**:
- Read sheet `recipes`
- Split `ingredients` on newlines → items
- Parse `steps` into ordered texts (strip leading `N.` / `N)` prefixes)
- Emit stable `sourceKey` + nutrition numbers + `sourcePage`
- Bump/set `VERSION` string when content changes

## R2 — Stable identity & re-seed semantics

**Decision**: Each recipe gets a stable `source_key` derived at import: normalized `category` + `|` + normalized `title` (trim, collapse internal whitespace). Local DB `id` is SQLDelight row id for navigation; upserts key off `source_key`.

**Reseed algorithm** (transaction):
1. Read `meta.recipes_catalog_version`; if equal to seed `VERSION` → no-op
2. Load seed recipes
3. Upsert each recipe by `source_key` (update fields)
4. Replace child rows: delete ingredients/steps for that recipe id, insert new ordered rows
5. Delete DB recipes whose `source_key` is absent from the new seed (full sync)
6. Write new version to `meta`

**Rationale**: Satisfies FR-014 / FR-015 (no duplicates; additions/changes apply). Title+category uniqueness holds in current xlsx (120 distinct pairs).

**Alternatives considered**:
| Option | Why rejected |
|--------|----------------|
| Auto-increment only | Unstable across re-import; duplicates |
| Row index as key | Breaks when rows inserted in the middle of the sheet |
| Hash of full body | Key changes on any typo fix → churn / broken deep links |

## R3 — Schema shape (flexibility vs YAGNI)

**Decision**: Normalized tables now:
- `recipe` — identity, title, category, nutrition, source metadata
- `recipe_ingredient` — `(recipe_id, position, text)`
- `recipe_step` — `(recipe_id, position, text)`

Do **not** pre-create unused columns for tags/media/favorites/product links. Document extension points (new tables or nullable columns later) in [data-model.md](./data-model.md).

**Rationale**: FR-016 asks for a structure that can grow without redesigning **core identity** — separate child tables + stable `source_key` deliver that. Empty speculative columns violate constitution YAGNI.

**Alternatives considered**:
| Option | Why rejected |
|--------|----------------|
| Single table with JSON blobs for ingredients/steps | Weaker querying; fights “numbered steps” as first-class rows |
| Fully normalized qty/unit/name now | Source is free text; parsing qty/unit is lossy for v1 |
| Wide recipe table with 10 future nulls | Speculative; migrations cheaper when needed |

## R4 — Module & UI ownership

**Decision**:
- `:feature:home` — category chips + recipe cards + existing address/catalog actions; `HomeStore` observes recipes and holds filter
- `:feature:recipes` — `RecipeDetailScreen` / Store / ViewModel only
- Domain `RecipeRepository` in `:core:domain`; impl + seeder in `:core:data`
- Trigger `RecipeCatalogSeeder.ensureSeeded()` once at data/DI startup (or first repository use)

**Rationale**: Spec places the list on Home; Clean Architecture forbids feature→feature internals. Detail is a separate screen → own Store (constitution). Seeding belongs in data.

**Alternatives considered**:
| Option | Why rejected |
|--------|----------------|
| Full recipes feature owning list + Home only links out | Spec wants cards **on** Home |
| Detail inside home package | Home Store becomes a dump; worse SRP |
| Use case layer for filter | Trivial filter — call repo from Store (YAGNI) |

## R5 — Filtering

**Decision**: Persist all recipes; filter in repository query (`observeRecipes(category: String?)` where `null` = all) or filter in Store from `observeAll()` — prefer **SQL `WHERE category = ?`** for a single source of truth and future scale.

Chip «Все категории» maps to `category = null`. Category chip labels = `DISTINCT category` ordered stably (alphabetical by locale string, or seed order — lock **alphabetical Russian text order** via Kotlin `sorted()` on category strings for predictability).

**Rationale**: ~120 rows either way is fine; SQL keeps Store thin and matches FR-006.

## R6 — Nutrition parsing

**Decision**: Import script parses xlsx nutrition cells to `Double` (or nullable Double if blank). UI formats for display (e.g. integer kcal, one decimal macros if needed). Domain stores doubles; missing values → UI fallback label (e.g. «—»).

**Rationale**: Source cells are numeric-looking strings today; keep domain simple.

## R7 — Navigation & filter preservation

**Decision**: Route `recipeDetail/{recipeId}` (Long local id). Home remains under the detail on the back stack so `HomeStore`/`ViewModel` retain selected chip without saving filter to DataStore.

**Rationale**: FR-011; matches existing NavHost patterns (catalog slug args).

## Resolved defaults (no open NEEDS CLARIFICATION)

| Topic | Default |
|-------|---------|
| Images | None (spec) |
| Default chip | «Все категории» |
| Nutrition on card | Yes |
| Steps | Ordered `RecipeStep` rows |
| Remote CMS | Out of scope; regenerate seed when xlsx updates |
| Search / favorites | Out of scope |
