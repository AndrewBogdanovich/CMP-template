# Implementation Plan: Design System & App Shell

**Branch**: `005-design-system-shell` | **Date**: 2026-12-04 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/005-design-system-shell/spec.md`

## Summary

Introduce a branded design system in `:core:ui` (teal–slate light/dark tokens + starter components), persist **System / Light / Dark** via DataStore-backed `ThemeRepository`, add `:feature:settings` for appearance selection, and restructure `composeApp` navigation into a bottom-bar shell with Home (catalog), Address (existing flow), and Settings. Add a Cursor rule so future UI grows the shared DS first. Material 3 remains the technical base; look diverges via tokens; native toggles/checkboxes stay standard.

## Technical Context

**Language/Version**: Kotlin 2.4.x (CMP), existing Swift iOS host  

**Primary Dependencies**: Compose Multiplatform, Material 3, MVIKotlin, Koin, DataStore, Navigation Compose; **no** new UI/theme libraries  

**Storage**: DataStore preferences key for `ThemeMode` via existing `AppPreferences`  

**Testing**: commonTest for theme preference mapping / default-System behavior; manual Android + iOS per [quickstart.md](./quickstart.md)  

**Target Platform**: Android (minSdk 24) + iOS 17+  

**Project Type**: Compose Multiplatform mobile app  

**Performance Goals**: Theme change visible &lt; 1s (SC-002); tab switches feel immediate; no network for theme  

**Constraints**: No custom Switch/Checkbox kit; no orange accents; no Address domain changes; Home tab = catalog (not recipe-feed root); visual tokens revisable after review  

**Scale/Scope**: 1 new feature module (settings); expand `:core:ui`; domain+data theme contract; root nav shell; 1 Cursor rule; light touch on Home address CTA if duplicated by tab  

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Gate | Status | Notes |
|------|--------|-------|
| SDD artifacts exist (spec → plan) | PASS | This plan + research/data-model/contracts/quickstart |
| Clean Architecture boundaries | PASS | Settings → domain/ui only; DataStore in `:core:data`; theme tokens/components in `:core:ui`; shell wiring in `composeApp` |
| Stack constraints | PASS | Material 3 + DataStore + Navigation + MVIKotlin + Koin; no alternate prefs/UI stack |
| SOLID / one Store per screen | PASS | `SettingsStore` for Settings; shell tab state can stay in composeApp without a Store if purely navigational |
| YAGNI / KISS | PASS | Starter DS components only; Settings v1 = theme only; no new module beyond `:feature:settings` |
| Human-readable / package | PASS | `com.pp.food.app` |

**Post-design re-check**: PASS — UI→Domain←Data preserved; nested tab graphs documented; DS rule is governance not a layer violation; recipe feed demoted from Home start without deleting routes needed for parallel work.

## Project Structure

### Documentation (this feature)

```text
specs/005-design-system-shell/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   ├── navigation.md
│   ├── theme-repository.md
│   └── design-system.md
└── tasks.md             # /speckit-tasks — not created here
```

### Source Code (repository root)

```text
.cursor/rules/
└── design-system.mdc                 # NEW — extend :core:ui before feature one-offs

core/domain/src/commonMain/kotlin/com/pp/food/app/domain/settings/
├── ThemeMode.kt                      # NEW
└── ThemeRepository.kt                # NEW

core/data/src/commonMain/kotlin/com/pp/food/app/data/
├── prefs/AppPreferences.kt           # UPDATE — theme_mode accessors
├── settings/ThemeRepositoryImpl.kt   # NEW
└── di/DataModule.kt                  # UPDATE — bind ThemeRepository

core/ui/src/commonMain/kotlin/com/pp/food/app/ui/
├── theme/
│   ├── ColorTokens.kt                # NEW — light/dark teal–slate
│   ├── TypeTokens.kt                 # NEW (or inline in AppTheme if tiny)
│   ├── ShapeTokens.kt                # NEW (optional if shapes stay minimal)
│   ├── Spacing.kt                    # NEW
│   └── AppTheme.kt                   # UPDATE — themeMode + dark scheme
└── components/
    ├── FoodNavigationBar.kt          # NEW — or shell-only in composeApp if thinner
    ├── SettingsOptionRow.kt          # NEW
    └── ScreenHeader.kt               # NEW — starter

feature/settings/                     # NEW :feature:settings
├── build.gradle.kts
└── src/commonMain/kotlin/com/pp/food/app/feature/settings/
    ├── di/SettingsModule.kt
    └── presentation/
        ├── SettingsScreen.kt
        ├── SettingsStore.kt
        └── SettingsViewModel.kt

composeApp/src/commonMain/kotlin/com/pp/food/app/
├── App.kt                            # UPDATE — collect theme, AppTheme(themeMode)
├── navigation/AppNavHost.kt          # UPDATE — bottom bar + nested tab graphs
└── di/KoinInit.kt                    # UPDATE — settingsModule

settings.gradle.kts                   # include :feature:settings

feature/home/.../HomeScreen.kt        # OPTIONAL cleanup — address CTA if redundant with Address tab
feature/addresses/...                 # SMALL nav callback tweaks (pop to list, not Home tab)
```

**Structure Decision**: Design tokens + shared composables live in `:core:ui`. Theme persistence follows domain←data. New `:feature:settings` owns Settings UX. App shell (Scaffold + tab NavHosts) stays in `composeApp` navigation, consuming DS components. Catalog and addresses remain in existing feature modules; Home tab start switches to catalog per spec.

## Complexity Tracking

> No constitution violations requiring justification.
