# Contract: RecipeRepository

**Package (logical)**: `com.pp.food.app.domain.recipe`  
**Impl**: `:core:data` → `RecipeRepositoryImpl` (+ `RecipeCatalogSeeder`)  
**Consumers**: `:feature:home`, `:feature:recipes` (via domain only)

## Interface (logical)

```kotlin
interface RecipeRepository {
    /** Ensures catalog seed applied for current payload version (idempotent). */
    suspend fun ensureSeeded()

    /** null category = all recipes. Order: category ASC, title ASC. */
    fun observeRecipes(category: String?): Flow<List<Recipe>>

    fun observeCategories(): Flow<List<String>>

    suspend fun getDetail(id: Long): RecipeDetail?
}
```

Seeding may be invoked from DI/startup **or** lazily inside the repository before first observe; callers may still call `ensureSeeded()` explicitly from Home bootstrap.

## Behavioral contract

### `ensureSeeded`

1. Compare `meta.recipes_catalog_version` to generated seed `VERSION`.
2. If equal → return immediately.
3. If different or missing → run transactional full sync per [research.md](../research.md) R2.
4. On corrupt/unreadable seed → fail with domain error; Home shows recoverable empty/error (other Home actions still work).

### `observeRecipes`

1. Emit current snapshot, then on any recipe table change.
2. `category == null` → all rows.
3. `category != null` → exact string match on stored category.
4. Ordering: `category ASC`, `title ASC` (then `id ASC` as tie-breaker).

### `observeCategories`

1. Distinct non-blank categories present in DB, sorted ascending.
2. Does **not** include the virtual «Все категории» label (UI adds that chip).

### `getDetail`

1. Unknown id → `null`.
2. Ingredients and steps ordered by `position` ascending.
3. Step display numbers are `position + 1` (presentation concern; domain may expose 0-based position).

## Errors (domain)

| Type | When |
|------|------|
| `RecipeSeedFailed` | Seed payload unreadable / transaction failed |
| (null detail) | Unknown id — not necessarily an exception |

No Android/iOS/SQL types leak through this interface.
