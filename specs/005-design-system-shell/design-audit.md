# Design audit (kmp-compose-design-system)

**Date**: 2026-12-04  
**Scanner**: `scan_design_violations.py` → 92 findings (mostly MaterialTheme usage + hardcoded strings; expected under Material-3 constitution).

## Decisions
| Skill recommendation | Project decision |
|---|---|
| No Material / ExperimentalStylesApi `:core:designsystem` | **Keep Material 3** (constitution). Apply skill *contracts* in `:core:ui` with `Food*` prefix. |
| AppScaffold + AppTopAppBar every screen | Adopt as `FoodScaffold` + `FoodTopAppBar` |
| Loading / empty / error primitives | Add `FoodLoadingState`, `FoodEmptyState`, `FoodErrorState` |
| Tokenized spacing (no raw `.dp`) | Expand `Spacing`; migrate primary screens |
| PRODUCT.md + design-system.md | Added |

## UX gaps addressed
- Inconsistent chrome (custom hero vs AppBar) → AppBar-only
- Missing picker AppBar
- Weak empty/loading/error affordances
- Root `safeDrawingPadding` fighting edge-to-edge AppBar
- Bottom bar not a DS component
- Product cards still raw surfaces

## Follow-ups (later)
- string resources / i18n
- Compose previews for DS components
- Optional detekt rules from skill (MaterialTheme rule would conflict with constitution)
