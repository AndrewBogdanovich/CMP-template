# Contract: Navigation (App Shell)

## Root chrome

- Persistent bottom `NavigationBar` with four destinations: **Home (recipes)**, **Catalog**, **Address**, **Settings**
- Cold start: selected tab = **Home**
- Content above the bar uses scaffold padding / insets so primary content is not obscured (FR-012)

## Tab → start destination

| Tab route id | Start screen | Module |
|--------------|--------------|--------|
| `home` | `HomeScreen` (recipes) | `:feature:home` |
| `catalog` | `CatalogHomeScreen` | `:feature:catalog` |
| `address` | `AddressListScreen` | `:feature:addresses` |
| `settings` | `SettingsScreen` | `:feature:settings` |

## Nested routes (preserve existing behavior)

### Home tab

| Route | Screen | Notes |
|-------|--------|-------|
| `recipes` (start) | HomeScreen | Recipe list + category chips |
| `recipeDetail/{recipeId}` | RecipeDetailScreen | Nested under Home |

### Catalog tab

| Route | Screen | Notes |
|-------|--------|-------|
| `catalog` (start) | CatalogHomeScreen | Store cards |
| `catalog/{slug}` | StoreCatalogScreen | Existing slug validation / pop on bad slug |

### Address tab

| Route | Screen | Notes |
|-------|--------|-------|
| `addressList` (start) | AddressListScreen | Existing list / empty / limit behavior |
| `addressPicker` | AddressPickerScreen | Existing picker / save / back |

Success paths that previously `popUpTo home` should target the **Address tab start** (`addressList`) or simply pop the picker — do **not** jump to Home tab unless product requires it. Prefer: after save, land on Address list (active address visible) or pop to list; Home tab no longer owns address entry as primary.

### Settings tab

| Route | Screen |
|-------|--------|
| `settings` (start) | SettingsScreen |

## Cross-tab rules

- Switching tabs does not clear nested stacks (retain per-tab back stack in memory for the session)
- System back: pop nested stack first; if at tab start, either stay or follow platform default (do not exit app unexpectedly from nested screens only)
- Remove Home → `addressList` as the **only** entry; Address tab is primary. Home may drop address CTA in a small cleanup if it duplicates the tab (domain unchanged)

## Labels / side effects

Settings Store example:

| Label / effect | Action |
|----------------|--------|
| (none required for theme) | Theme apply via repository Flow → root `AppTheme` |
| Optional `ThemeSaved` | No navigation |
