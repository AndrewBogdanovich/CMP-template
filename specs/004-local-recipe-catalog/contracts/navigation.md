# Contract: Navigation (Local Recipe Catalog)

## Routes

| Route id | Screen | Module |
|----------|--------|--------|
| `home` | HomeScreen (address + catalog actions + recipe chips/cards) | `:feature:home` |
| `recipeDetail/{recipeId}` | RecipeDetailScreen | `:feature:recipes` |
| `addressList` / `addressPicker` / `catalog` / `catalog/{slug}` | unchanged | existing features |

Start destination: `home`.

`recipeId` is the local SQLDelight `recipe.id` (`Long` / nav string).

## Transitions

| From | Trigger | To | Stack behavior |
|------|---------|-----|----------------|
| Home | Tap recipe card | `recipeDetail/{id}` | push |
| RecipeDetail | System/back | `home` | pop |
| Home | Address / Catalog controls | existing routes | unchanged |

Filter chip selection is **not** encoded in the URL; it lives in `HomeStore` state retained while Home stays on the back stack (FR-011).

## Home display contract (recipes section)

- Chips: leading «Все категории» (default selected) + distinct categories from repository.
- Selecting a chip filters the recipe list only; does not navigate.
- Each card: title, category, nutrition (kcal / protein / fat / carbs per 100 g); **no** image.
- Empty catalog / seed failure: inline empty or error for the recipes block; address + catalog controls remain.
- Empty filter result: empty-state for the list; chips remain usable.

## Labels / side effects (Stores → Nav)

| Store | Label | Nav action |
|-------|-------|------------|
| HomeStore | `OpenAddressList` | navigate `addressList` (existing) |
| HomeStore | `OpenCatalog` | navigate `catalog` (existing) |
| HomeStore | `OpenRecipe(id)` | navigate `recipeDetail/{id}` |
| RecipeDetailStore | (optional `NavigateBack`) | pop — or rely on system back only |

## Out of scope for nav

- Deep links / app links to recipes
- Nested recipe tabs
- Passing category filter as nav arg
