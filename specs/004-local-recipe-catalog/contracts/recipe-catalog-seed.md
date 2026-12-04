# Contract: Recipe Catalog Seed

**Authoring source**: `external_resources/recipes.xlsx` (sheet `recipes`)  
**Runtime artifact**: generated `:core:data` payload `RecipesCatalogSeed` (version + recipes)  
**Producer**: `scripts/import_recipes_xlsx.py` (or equivalent agent-run importer)  
**Consumer**: `RecipeCatalogSeeder` in `:core:data`

## XLSX columns (input)

| Column | Required | Mapping |
|--------|----------|---------|
| `category` | yes | `Recipe.category` |
| `title` | yes | `Recipe.title` |
| `ingredients` | yes | newline-split → `RecipeIngredient.text` |
| `steps` | yes | parsed ordered → `RecipeStep.text` |
| `kcal_per_100g` | no | `nutrition.kcal` |
| `protein` | no | `nutrition.protein` |
| `fat` | no | `nutrition.fat` |
| `carbs` | no | `nutrition.carbs` |
| `source_page` | no | `sourcePage` |

## Generated payload (logical)

```kotlin
object RecipesCatalogSeed {
    const val VERSION: String  // bump when content changes
    val recipes: List<SeedRecipe>
}

data class SeedRecipe(
    val sourceKey: String,
    val title: String,
    val category: String,
    val kcal: Double?,
    val protein: Double?,
    val fat: Double?,
    val carbs: Double?,
    val sourcePage: Int?,
    val ingredients: List<String>,  // ordered lines
    val steps: List<String>,        // ordered, prefixes stripped
)
```

Exact packaging (Kotlin object vs decode-from-embedded-JSON) is an implement detail; contract is: **versioned, complete catalog available offline in commonMain**.

## Transform rules

1. **sourceKey** = `normalize(category) + "|" + normalize(title)` where normalize = trim + collapse whitespace.
2. Skip rows with blank title or category.
3. **ingredients**: split on `\n`, trim, drop empties; preserve order.
4. **steps**: split on `\n`, trim, drop empties; strip leading `/^\d+[.)]\s*/`; preserve order; assign `position` 0..n-1.
5. Nutrition: parse number; invalid/blank → null.
6. Duplicate sourceKeys in one sheet → last row wins (importer should log a warning).

## Versioning workflow

1. Edit `external_resources/recipes.xlsx`.
2. Run importer → regenerate seed + set new `VERSION` (e.g. date-based `2026-12-04.1`).
3. Ship in app build; on launch seeder detects version mismatch and syncs DB.

No in-app download of xlsx; no CMS API in v1.

## Non-goals

- Reading `receipts.pdf`
- Image extraction
- Runtime Excel parsing
- Partial/manual SQL edits as the normal update path
