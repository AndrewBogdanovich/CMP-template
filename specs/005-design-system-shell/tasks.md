# Tasks: Design System & App Shell

**Input**: Design documents from `/specs/005-design-system-shell/`

**Prerequisites**: plan.md (required), spec.md (required for user stories), research.md, data-model.md, contracts/

**Tests**: Not requested as TDD in spec. Optional `commonTest` for theme default/mapping in Polish. Primary validation via [quickstart.md](./quickstart.md).

**Organization**: Tasks grouped by user story (US1–US4) for incremental delivery. Theme domain/data + `AppTheme(themeMode)` are Foundational so shell and Settings can share one appearance pipeline.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies on incomplete work)
- **[Story]**: US1 / US2 / US3 / US4 for story phases only
- Exact file paths included

## Path Conventions

CMP multi-module layout per plan.md (`feature/`, `core/`, `composeApp/`, `.cursor/rules/`).

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Wire `:feature:settings` module into the project

- [x] T001 Include `:feature:settings` in `settings.gradle.kts`
- [x] T002 Create `:feature:settings` module scaffold mirroring `:feature:home` in `feature/settings/build.gradle.kts` (domain, ui, MVIKotlin, Koin, Compose)
- [x] T003 [P] Add package placeholders under `feature/settings/src/commonMain/kotlin/com/pp/food/app/feature/settings/` (`di/`, `presentation/`)
- [x] T004 Register `projects.feature.settings` in `composeApp/build.gradle.kts` commonMain dependencies
- [x] T005 Register empty/stub `settingsModule` in `composeApp/src/commonMain/kotlin/com/pp/food/app/di/KoinInit.kt`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Theme domain contract, DataStore persistence, and `AppTheme` that accepts `ThemeMode` — required before shell/Settings/DS stories

**⚠️ CRITICAL**: No user story work until this phase completes

- [x] T006 [P] Create `ThemeMode` enum in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/settings/ThemeMode.kt` citing data-model.md `ThemeMode.value` (`System` \| `Light` \| `Dark`)
- [x] T007 Define `ThemeRepository` in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/settings/ThemeRepository.kt` per contracts/theme-repository.md (`observeThemeMode`, `setThemeMode`)
- [x] T008 Add theme preference accessors on `core/data/src/commonMain/kotlin/com/pp/food/app/data/prefs/AppPreferences.kt` (key `theme_mode`; strings `system`/`light`/`dark`; default/unknown → System per data-model.md `ThemeMode.value` and FR-014)
- [x] T009 Implement `ThemeRepositoryImpl` in `core/data/src/commonMain/kotlin/com/pp/food/app/data/settings/ThemeRepositoryImpl.kt` mapping DataStore ↔ `ThemeMode` per contracts/theme-repository.md
- [x] T010 Bind `ThemeRepository` in `core/data/src/commonMain/kotlin/com/pp/food/app/data/di/DataModule.kt`
- [x] T011 Update `AppTheme` in `core/ui/src/commonMain/kotlin/com/pp/food/app/ui/theme/AppTheme.kt` to accept `themeMode: ThemeMode`, resolve EffectiveAppearance (data-model.md), and apply light + dark Material 3 schemes (cool teal–slate; no orange) per contracts/design-system.md

**Checkpoint**: Theme can be read/written and applied at the Compose root; stories can start

---

## Phase 3: User Story 1 — Bottom navigation shell (Priority: P1) 🎯 MVP

**Goal**: Persistent bottom bar with Home (catalog), Address (existing flow), Settings placeholder/destination; content not obscured

**Independent Test**: Cold start → three tabs; Home shows catalog; Address list/picker works; Settings destination opens; scroll content clears the bar (spec US1 / quickstart §1, §5)

### Implementation for User Story 1

- [x] T012 [US1] Restructure `composeApp/src/commonMain/kotlin/com/pp/food/app/navigation/AppNavHost.kt` into Scaffold + bottom `NavigationBar` with tabs Home / Address / Settings per contracts/navigation.md
- [x] T013 [US1] Implement Home tab nested graph in `AppNavHost.kt` with start `CatalogHomeScreen` and nested `catalog/{slug}` (preserve slug validation); keep recipe detail routable per contracts/navigation.md
- [x] T014 [US1] Implement Address tab nested graph in `AppNavHost.kt` with start `AddressListScreen` + `AddressPickerScreen`; adjust post-save/back to land on address list (not Home tab) per contracts/navigation.md
- [x] T015 [US1] Add Settings tab destination in `AppNavHost.kt` (placeholder composable OK until US2 wires real screen)
- [x] T016 [US1] Ensure scaffold/content padding + safe areas so tab content is not obscured by the bar in `AppNavHost.kt` and/or `composeApp/src/commonMain/kotlin/com/pp/food/app/App.kt` (FR-012)
- [x] T017 [US1] Optional cleanup: remove redundant Address CTA from `feature/home/src/commonMain/kotlin/com/pp/food/app/feature/home/presentation/HomeScreen.kt` if that screen remains reachable nested (domain unchanged)

**Checkpoint**: US1 MVP — three-tab shell with catalog + address flows

---

## Phase 4: User Story 2 — Theme selection System / Light / Dark (Priority: P1)

**Goal**: Settings appearance controls; immediate apply; persist across restarts; System follows OS

**Independent Test**: Switch Light/Dark/System → UI updates &lt;1s; force-quit restores choice; System tracks device appearance (spec US2 / quickstart §2–3)

### Implementation for User Story 2

- [x] T018 [US2] Implement `SettingsStore` (+ factory) in `feature/settings/src/commonMain/kotlin/com/pp/food/app/feature/settings/presentation/SettingsStore.kt` observing/setting `ThemeRepository` with named intent handlers; state exposes selected `ThemeMode` citing data-model.md `ThemeMode.value`
- [x] T019 [US2] Implement thin `SettingsViewModel` in `feature/settings/src/commonMain/kotlin/com/pp/food/app/feature/settings/presentation/SettingsViewModel.kt` (`stateFlow` / `accept` only)
- [x] T020 [US2] Implement `SettingsScreen` in `feature/settings/src/commonMain/kotlin/com/pp/food/app/feature/settings/presentation/SettingsScreen.kt` with System / Light / Dark choices (standard Material selection controls; no custom Switch kit)
- [x] T021 [US2] Complete `settingsModule` in `feature/settings/src/commonMain/kotlin/com/pp/food/app/feature/settings/di/SettingsModule.kt` (StoreFactory, ViewModel)
- [x] T022 [US2] Replace Settings tab placeholder with `SettingsScreen` in `composeApp/src/commonMain/kotlin/com/pp/food/app/navigation/AppNavHost.kt`
- [x] T023 [US2] Collect `ThemeRepository.observeThemeMode()` in `composeApp/src/commonMain/kotlin/com/pp/food/app/App.kt` and pass into `AppTheme` so all tabs update immediately

**Checkpoint**: US1 + US2 — shell + persisted theme UX

---

## Phase 5: User Story 3 — Shared design language (Priority: P2)

**Goal**: Tokenized teal–slate light/dark language + starter pre-styled building blocks used by shell/Settings; standard toggles/checkboxes kept

**Independent Test**: Visual review of shell + Settings (+ primary chrome) for coherent tokens, no orange, readable light/dark (spec US3 / quickstart §4)

### Implementation for User Story 3

- [x] T024 [P] [US3] Extract/define color tokens in `core/ui/src/commonMain/kotlin/com/pp/food/app/ui/theme/ColorTokens.kt` (light + dark; cool teal–slate; no orange) per contracts/design-system.md
- [x] T025 [P] [US3] Add spacing (and shapes/type if needed) in `core/ui/src/commonMain/kotlin/com/pp/food/app/ui/theme/Spacing.kt` (and optional `TypeTokens.kt` / `ShapeTokens.kt`) per contracts/design-system.md
- [x] T026 [US3] Wire tokens into `core/ui/src/commonMain/kotlin/com/pp/food/app/ui/theme/AppTheme.kt` Material schemes/typography/shapes
- [x] T027 [P] [US3] Add starter `ScreenHeader` in `core/ui/src/commonMain/kotlin/com/pp/food/app/ui/components/ScreenHeader.kt`
- [x] T028 [P] [US3] Add starter `SettingsOptionRow` in `core/ui/src/commonMain/kotlin/com/pp/food/app/ui/components/SettingsOptionRow.kt`
- [x] T029 [US3] Refactor `SettingsScreen` to use DS components/tokens in `feature/settings/.../SettingsScreen.kt`
- [x] T030 [US3] Apply DS styling to bottom bar / shell chrome in `composeApp/.../navigation/AppNavHost.kt` (and optional `FoodNavigationBar` in `core/ui/.../components/` if extracted)

**Checkpoint**: Shared visual language on shell + Settings; revisable token file(s)

---

## Phase 6: User Story 4 — Design system grows with new UI (Priority: P3)

**Goal**: Project contributor guidance requires extending `:core:ui` before feature one-off styling

**Independent Test**: Rule file exists and states DS-first extension; Settings/shell already consume shared building blocks (spec US4 / quickstart §6)

### Implementation for User Story 4

- [x] T031 [US4] Add `.cursor/rules/design-system.mdc` requiring new repeated UI to extend `:core:ui` tokens/components first (FR-013 / contracts/design-system.md)

**Checkpoint**: Governance in place for ongoing DS growth

---

## Phase 7: Polish & Cross-Cutting Concerns

**Purpose**: Validation and small consistency fixes across stories

- [x] T032 [P] Optional commonTest for theme default/unknown → System in `core/data/src/commonTest/kotlin/com/pp/food/app/data/settings/` (or prefs test) per data-model.md `ThemeMode.value`
- [x] T033 Confirm address/catalog happy paths still work after shell; fix nav regressions in `AppNavHost.kt` / address screens if found
- [x] T034 Run [quickstart.md](./quickstart.md) manual checklist (SC-001…SC-006) on Android (and iOS if available)
- [x] T035 [P] Trim dead sample preference API from `AppPreferences.kt` only if unused after theme accessors land (YAGNI cleanup)

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies
- **Foundational (Phase 2)**: Depends on Setup — **BLOCKS** all user stories
- **US1 (Phase 3)**: After Foundational — MVP shell
- **US2 (Phase 4)**: After Foundational; integrates with US1 Settings tab slot (T015 → T022)
- **US3 (Phase 5)**: After Foundational; best after US2 so Settings can adopt DS rows (can start tokens in parallel with US2)
- **US4 (Phase 6)**: After US3 components exist (or parallel once DS surface is clear)
- **Polish (Phase 7)**: After desired stories complete

### User Story Dependencies

- **US1 (P1)**: No dependency on US2–US4; Settings tab may be placeholder
- **US2 (P1)**: Needs Foundational theme pipeline; needs US1 Settings tab destination (or can ship Settings-only route temporarily)
- **US3 (P2)**: Needs Foundational `AppTheme`; refines US1/US2 UI
- **US4 (P3)**: Documentation/rule; independent once DS path is known

### Within Each User Story

- Domain/data before presentation where applicable
- Wire DI before screens that need ViewModels
- Nested nav before tab polish
- Story complete before next priority when sequencing solo

### Parallel Opportunities

- T003 with T004 after T001–T002 started
- T006 parallel with early Setup finishing
- T024 / T025 / T027 / T028 parallel within US3
- T032 / T035 parallel in Polish
- After Foundational: US3 token files can proceed while US1 nav is built (different files)

---

## Parallel Example: User Story 3

```bash
# Tokens / components in parallel (different files):
Task: "ColorTokens.kt in core/ui/.../theme/"
Task: "Spacing.kt in core/ui/.../theme/"
Task: "ScreenHeader.kt in core/ui/.../components/"
Task: "SettingsOptionRow.kt in core/ui/.../components/"
```

---

## Parallel Example: Foundational

```bash
Task: "ThemeMode.kt in core/domain/.../settings/"
# then ThemeRepository interface; AppPreferences + Impl can follow in sequence on shared prefs file
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Phase 1 Setup  
2. Phase 2 Foundational (theme pipeline — needed for later stories; keep AppTheme usable)  
3. Phase 3 US1 shell  
4. **STOP and VALIDATE** tabs + catalog + address  

### Incremental Delivery

1. Setup + Foundational → theme ready  
2. US1 → bottom bar MVP  
3. US2 → Settings theme UX  
4. US3 → tokenized look + components  
5. US4 → Cursor rule  
6. Polish → quickstart  

### Parallel Team Strategy

1. Shared: Setup + Foundational  
2. Dev A: US1 nav shell  
3. Dev B: US2 Settings (against placeholder tab)  
4. Dev C: US3 tokens/components  
5. US4 + Polish once UI lands  

---

## Notes

- [P] = different files, no incomplete-task dependencies  
- Home tab **start** = catalog (`CatalogHomeScreen`), not recipe `HomeScreen`  
- Do not change address domain behavior; only navigation landing targets  
- Visual tokens intentionally easy to revise after first visual review  
- Commit after each task or logical group when asked  
