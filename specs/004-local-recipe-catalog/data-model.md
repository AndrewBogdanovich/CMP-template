# Data Model: Local Recipe Catalog

**Feature**: `004-local-recipe-catalog` | **Date**: 2026-12-04

## Domain entities

### RecipeNutrition

Per 100 g values from the catalog source.

| Field | Type | Notes |
|-------|------|--------|
| `kcal` | Double? | Energy |
| `protein` | Double? | g |
| `fat` | Double? | g |
| `carbs` | Double? | g |

### Recipe

List/card model (also the header portion of detail).

| Field | Type | Notes |
|-------|------|--------|
| `id` | Long | Local DB identity (nav arg) |
| `sourceKey` | String | Stable import key (`category\|title` normalized) |
| `title` | String | Required, non-blank |
| `category` | String | Required; used for chips |
| `nutrition` | RecipeNutrition | May have null fields |
| `sourcePage` | Int? | Optional page ref from xlsx |

### RecipeIngredient

| Field | Type | Notes |
|-------|------|--------|
| `id` | Long | Local row id |
| `recipeId` | Long | Parent |
| `position` | Int | 0-based order in list |
| `text` | String | Full ingredient line from source |

### RecipeStep

| Field | Type | Notes |
|-------|------|--------|
| `id` | Long | Local row id |
| `recipeId` | Long | Parent |
| `position` | Int | 0-based; UI shows `position + 1` |
| `text` | String | Instruction without leading `N.` prefix when stripped at import |

### RecipeDetail

| Field | Type | Notes |
|-------|------|--------|
| `recipe` | Recipe | Header + nutrition |
| `ingredients` | List&lt;RecipeIngredient&gt; | Ordered by `position` |
| `steps` | List&lt;RecipeStep&gt; | Ordered by `position` |

### RecipeListFilter (presentation)

| Value | Meaning |
|-------|---------|
| `All` | «Все категории» — no category predicate |
| `Category(name)` | Exact match on `Recipe.category` |

### CatalogSourceVersion

String stored in `meta` under key `recipes_catalog_version`; compared to generated seed `VERSION`.

## Persistence (SQLDelight)

```sql
CREATE TABLE recipe (
  id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
  source_key TEXT NOT NULL UNIQUE,
  title TEXT NOT NULL,
  category TEXT NOT NULL,
  kcal REAL,
  protein REAL,
  fat REAL,
  carbs REAL,
  source_page INTEGER
);

CREATE TABLE recipe_ingredient (
  id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
  recipe_id INTEGER NOT NULL,
  position INTEGER NOT NULL,
  text TEXT NOT NULL,
  FOREIGN KEY (recipe_id) REFERENCES recipe(id) ON DELETE CASCADE
);

CREATE TABLE recipe_step (
  id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
  recipe_id INTEGER NOT NULL,
  position INTEGER NOT NULL,
  text TEXT NOT NULL,
  FOREIGN KEY (recipe_id) REFERENCES recipe(id) ON DELETE CASCADE
);

-- Existing meta table:
-- key TEXT PRIMARY KEY, value TEXT
-- recipes_catalog_version → seed VERSION string
```

Logical queries:
- `observeAll` — all recipes, stable order (`category ASC`, `title ASC`)
- `observeByCategory(category)` — filtered
- `selectDistinctCategories`
- `selectDetail(id)` — recipe + child lists
- `upsertRecipe` / `deleteIngredientsForRecipe` / `deleteStepsForRecipe` / `insertIngredient` / `insertStep`
- `deleteRecipesNotIn(sourceKeys)`
- `meta` get/set for version

SQLite FK enforcement: enable foreign_keys on driver if not already (verify during implement).

## Validation rules

| Rule | Enforcement |
|------|-------------|
| title / category / source_key non-blank | Import script + repo upsert rejects blank |
| source_key unique | UNIQUE constraint + upsert |
| ingredient/step text non-blank | Skip empty lines at import |
| step order contiguous from 0 | Import assigns positions; UI numbers from 1 |
| Same seed version → no write | Seeder no-op |
| New seed version → full sync | Upsert + delete missing keys |

## State transitions

```text
[Fresh install]
    Seeder runs → meta version set → Home shows cards (All)

[Chip: Category X]
    Home list shows only category X

[Open detail]
    Load RecipeDetail by id → show ingredients + numbered steps

[Back]
    Home still has previous chip (ViewModel retained on back stack)

[App update with new seed VERSION]
    Seeder upserts/deletes → Home reflects new catalog
```

## Extension points (future, not v1 schema)

| Future need | Likely approach |
|-------------|-----------------|
| Tags | `recipe_tag` + `tag` tables |
| Media / images | `recipe_media` or nullable `image_uri` on `recipe` |
| Cook time / servings | nullable columns on `recipe` |
| Normalized qty/unit | expand `recipe_ingredient` or replace `text` with structured fields + keep `text` display fallback |
| Favorites | `recipe_favorite(user-local)` table |
| Link to store product | `recipe_ingredient_product_link` |

Core identity (`id` / `source_key`) stays unchanged.
