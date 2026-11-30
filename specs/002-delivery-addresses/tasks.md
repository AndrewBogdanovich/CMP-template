# Tasks: Delivery Addresses

**Input**: Design documents from `/specs/002-delivery-addresses/`

**Prerequisites**: plan.md (required), spec.md (required for user stories), research.md, data-model.md, contracts/

**Tests**: Not requested as TDD in spec; plan mentions optional commonTest for repo rules — covered lightly in Polish only if time. Primary validation via quickstart.md.

**Organization**: Tasks grouped by user story for incremental delivery (P1 → P2 → P3).

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies on incomplete work)
- **[Story]**: US1 / US2 / US3 for story phases only
- Exact file paths included

## Path Conventions

CMP multi-module layout per plan.md (`feature/`, `core/`, `composeApp/`, `iosApp/`).

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Wire new module and MapLibre dependency catalog entries

- [x] T001 Include `:feature:addresses` in `settings.gradle.kts`
- [x] T002 Add MapLibre Compose version + library aliases in `gradle/libs.versions.toml` (maplibre-compose ~0.20.x + Android Vulkan runtime)
- [x] T003 Create `:feature:addresses` module scaffold mirroring `:feature:home` in `feature/addresses/build.gradle.kts` (domain, ui, MVIKotlin, Koin, Compose; MapLibre in commonMain + androidMain runtimeOnly)
- [x] T004 [P] Add empty package placeholders under `feature/addresses/src/commonMain/kotlin/com/pp/food/app/feature/addresses/` (`di/`, `presentation/list/`, `presentation/picker/`)
- [x] T005 Register `projects.feature.addresses` in `composeApp/build.gradle.kts` commonMain dependencies

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Domain ports, SQLDelight schema, Photon/location data, DI — required before any story UI

**⚠️ CRITICAL**: No user story work until this phase completes

- [x] T006 [P] Create `GeoPoint` (`latitude`, `longitude`) in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/address/GeoPoint.kt` per data-model.md `GeoPoint`
- [x] T007 [P] Create `DeliveryAddress` in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/address/DeliveryAddress.kt` citing data-model.md fields `DeliveryAddress.id`, `city`, `street`, `house`, `building`, `latitude`, `longitude`, `isActive`, `createdAtEpochMs`
- [x] T008 [P] Create `AddressSuggestion` in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/address/AddressSuggestion.kt` citing data-model.md `AddressSuggestion.label`, `city`, `street`, `house`, `building`, `point`, `countryCode`
- [x] T009 [P] Create `NewDeliveryAddress` + domain error types in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/address/DeliveryAddressModels.kt` per contracts/delivery-address-repository.md
- [x] T010 Define `DeliveryAddressRepository` in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/address/DeliveryAddressRepository.kt` per contracts/delivery-address-repository.md
- [x] T011 [P] Define `GeocodingRepository` in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/address/GeocodingRepository.kt` per contracts/geocoding-api.md
- [x] T012 [P] Define `DeviceLocationProvider` in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/address/DeviceLocationProvider.kt` per contracts/geocoding-api.md
- [x] T013 Add SQLDelight schema `delivery_address` + queries in `core/data/src/commonMain/sqldelight/com/pp/food/app/data/db/DeliveryAddress.sq` matching data-model.md persistence (`city`, `street`, `house`, `building`, `latitude`, `longitude`, `is_active`, `created_at_epoch_ms`)
- [x] T014 [P] Implement `DeliveryAddressMapper` in `core/data/src/commonMain/kotlin/com/pp/food/app/data/address/DeliveryAddressMapper.kt` (SQL ↔ domain; normalize blank `DeliveryAddress.building` → null per data-model.md)
- [x] T015 Implement `DeliveryAddressRepositoryImpl` in `core/data/src/commonMain/kotlin/com/pp/food/app/data/address/DeliveryAddressRepositoryImpl.kt` (observe newest-first, observeActive, count, saveAsActive with dedup/limit/single-active, setActive, delete succession per contracts/delivery-address-repository.md and data-model.md validation rules for `city`/`street`/`house` required)
- [x] T016 [P] Add Photon DTOs + mapper in `core/data/src/commonMain/kotlin/com/pp/food/app/data/address/PhotonDtos.kt` and `PhotonMapper.kt`
- [x] T017 Implement `GeocodingRepositoryImpl` (Photon suggest/reverse, `countrycode=BY`, BY reject) in `core/data/src/commonMain/kotlin/com/pp/food/app/data/address/GeocodingRepositoryImpl.kt` per contracts/geocoding-api.md
- [x] T018 [P] Implement Android `DeviceLocationProvider` in `core/data/src/androidMain/kotlin/com/pp/food/app/data/location/DeviceLocationProvider.android.kt`
- [x] T019 [P] Implement iOS `DeviceLocationProvider` in `core/data/src/iosMain/kotlin/com/pp/food/app/data/location/DeviceLocationProvider.ios.kt`
- [x] T020 Bind address repos + location provider in `core/data/src/commonMain/kotlin/com/pp/food/app/data/di/DataModule.kt`
- [x] T021 Add Android location permissions in `composeApp/src/androidMain/AndroidManifest.xml`
- [x] T022 [P] Add iOS location usage strings (and MapLibre linker flags if missing) in `iosApp/iosApp/Info.plist` / Xcode `OTHER_LDFLAGS` per research.md R1

**Checkpoint**: Domain + data + permissions ready; stories can start

---

## Phase 3: User Story 1 — Choose and save a delivery address (Priority: P1) 🎯 MVP

**Goal**: Home entry → list empty CTA → picker (map + search) → Save → Home shows «текущий адрес»

**Independent Test**: From Home with no addresses, open list → picker → select Belarus address via search or map → Save → Home shows current address; survives restart (spec US1 / quickstart A–B)

### Implementation for User Story 1

- [x] T023 [P] [US1] Create `AddressesModule` Koin module in `feature/addresses/src/commonMain/kotlin/com/pp/food/app/feature/addresses/di/AddressesModule.kt`
- [x] T024 [US1] Register `addressesModule` in `composeApp/src/commonMain/kotlin/com/pp/food/app/di/KoinInit.kt`
- [x] T025 [US1] Extend `Routes` + `AppNavHost` for `addressList` / `addressPicker` and Home navigation hooks in `composeApp/src/commonMain/kotlin/com/pp/food/app/navigation/AppNavHost.kt` per contracts/navigation.md
- [x] T026 [US1] Update `HomeStore` / `HomeViewModel` / `HomeScreen` in `feature/home/src/commonMain/kotlin/com/pp/food/app/feature/home/presentation/` to observe active address (`DeliveryAddress.city`/`street`/`house`/`building` display line per data-model.md), show entry button, emit navigate-to-list Label
- [x] T027 [P] [US1] Implement `AddressListStore` + `AddressListViewModel` skeleton (empty state + Add → picker Label only) in `feature/addresses/src/commonMain/kotlin/com/pp/food/app/feature/addresses/presentation/list/`
- [x] T028 [US1] Implement `AddressListScreen` empty state + Add CTA in `feature/addresses/src/commonMain/kotlin/com/pp/food/app/feature/addresses/presentation/list/AddressListScreen.kt`
- [x] T029 [P] [US1] Implement `AddressPickerStore` + `AddressPickerViewModel` in `feature/addresses/src/commonMain/kotlin/com/pp/food/app/feature/addresses/presentation/picker/` owning `AddressDraft` fields per data-model.md (`query`, `suggestions`, `pin`, display-only `city`/`street`/`house`/`building`, `canSave`, `error`); GPS/Minsk centers pin only (no auto reverse); debounce suggest; tap/drag → reverse; Save → `saveAsActive` → NavigateHome Label
- [x] T030 [US1] Implement `AddressPickerScreen` with MapLibre map (OpenFreeMap liberty style), search suggestions, display-only address readout, Save button in `feature/addresses/src/commonMain/kotlin/com/pp/food/app/feature/addresses/presentation/picker/AddressPickerScreen.kt` (no manual edit of `city`/`street`/`house`/`building`)
- [x] T031 [US1] Wire NavHost Label collectors: list→picker, picker Save→popUpTo Home per contracts/navigation.md in `composeApp/src/commonMain/kotlin/com/pp/food/app/navigation/AppNavHost.kt`
- [x] T032 [US1] Enforce Belarus reject + incomplete required fields block Save (`DeliveryAddress.city`/`street`/`house` required; `building` optional per data-model.md) in picker Store + user-visible errors

**Checkpoint**: US1 MVP — save via search/map and see address on Home

---

## Phase 4: User Story 2 — Switch among saved addresses (Priority: P2)

**Goal**: List shows all saved addresses with active mark; selecting another returns to Home with updated current address

**Independent Test**: Seed/save 2+ addresses; open list; activate non-active; land on Home with new current line; survives restart (spec US2 / quickstart C)

### Implementation for User Story 2

- [x] T033 [US2] Extend `AddressListStore` to observe `DeliveryAddressRepository.observeAll()` and highlight `DeliveryAddress.isActive` in `feature/addresses/src/commonMain/kotlin/com/pp/food/app/feature/addresses/presentation/list/AddressListStore.kt`
- [x] T034 [US2] Add list item UI + select-active Intent calling `setActive(id)` then NavigateHome Label in `feature/addresses/.../presentation/list/AddressListScreen.kt` and Store
- [x] T035 [US2] Confirm Home `observeActive()` refreshes current address line after return in `feature/home/.../HomeStore.kt` / `HomeScreen.kt`
- [x] T036 [US2] Disable/hide Add when `count() >= 10` on list per data-model.md max-10 rule in `AddressListStore` / `AddressListScreen`

**Checkpoint**: US1 + US2 — switch active from list to Home

---

## Phase 5: User Story 3 — Delete a saved address (Priority: P3)

**Goal**: Delete from list with active succession / empty-state CTA; Home clears when none remain

**Independent Test**: Delete inactive/active/last per quickstart D; verify next/first active and empty CTA (spec US3)

### Implementation for User Story 3

- [x] T037 [US3] Add delete Intent in `AddressListStore` calling `DeliveryAddressRepository.delete` (succession already in repo T015) in `feature/addresses/.../presentation/list/AddressListStore.kt`
- [x] T038 [US3] Add delete affordance on list rows (immediate delete, no confirm — research.md R3) in `AddressListScreen.kt`
- [x] T039 [US3] After delete last, show empty state CTA to picker; ensure Home clears current address via `observeActive()` in list screen + Home
- [x] T040 [US3] Keep Add → picker path when under limit after deletions in `AddressListScreen.kt`

**Checkpoint**: All three stories independently functional

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Platform polish, attribution, quickstart validation

- [x] T041 [P] Ensure OSM/OpenFreeMap/Photon attribution visible on picker map in `AddressPickerScreen.kt`
- [x] T042 [P] Harden stale geocode cancellation + debounce in `AddressPickerStore.kt`
- [x] T043 Verify Android + iOS location permission UX (deny → Minsk) against quickstart Scenario A step 3
- [x] T044 Run manual scenarios A–F from `specs/002-delivery-addresses/quickstart.md` on Android; note iOS smoke for map/list/save
- [x] T045 [P] Optional: unit tests for save limit/dedup/delete succession in `core/data/src/commonTest/` (only if time; not blocking)

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: Start immediately
- **Foundational (Phase 2)**: Depends on Setup — **blocks all stories**
- **US1 (Phase 3)**: After Foundational — MVP
- **US2 (Phase 4)**: After US1 list/picker navigation exists (extends list Store/UI)
- **US3 (Phase 5)**: After US2 list UI (extends same screens)
- **Polish (Phase 6)**: After desired stories

### User Story Dependencies

- **US1 (P1)**: Foundation only — delivers Home + empty list + picker + save
- **US2 (P2)**: Builds on US1 list/Home navigation — independently testable with 2 saved addresses
- **US3 (P3)**: Builds on US2 list — delete/empty independently testable

### Within Each Story

- Domain/data already in Phase 2
- Store before Screen where logic-heavy
- Nav wiring before end-to-end manual check

### Parallel Opportunities

- T006–T009, T011–T012 parallel after Setup
- T014, T016, T018–T019, T022 parallel once interfaces/schema exist
- T023 and T027/T029 skeleton work can overlap after DI registration plan is clear
- T041–T042, T045 parallel in Polish

---

## Parallel Example: Foundational

```bash
# After T010–T013 interfaces/schema exist:
Task: "T014 DeliveryAddressMapper"
Task: "T016 Photon DTOs + mapper"
Task: "T018 Android DeviceLocationProvider"
Task: "T019 iOS DeviceLocationProvider"
```

## Parallel Example: User Story 1

```bash
Task: "T027 AddressListStore skeleton"
Task: "T029 AddressPickerStore + ViewModel"
# then screens T028 / T030
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Phase 1 Setup  
2. Phase 2 Foundational  
3. Phase 3 US1  
4. **STOP** — validate quickstart A–B  
5. Demo Home → save → current address  

### Incremental Delivery

1. US1 MVP (save + Home)  
2. US2 switch active  
3. US3 delete + empty  
4. Polish + full quickstart A–F  

### Parallel Team Strategy

1. Together: Setup + Foundational  
2. Dev A: US1 picker/map  
3. Dev B: Home + list shell (then US2/US3 sequentially on list)  

---

## Notes

- [P] = different files, safe parallel
- Cite data-model.md for constrained fields instead of restating rules
- No feature → `:core:data` imports
- MapLibre only in `:feature:addresses` presentation
- Commit after each task or logical group
- Suggested MVP scope: **Phases 1–3 (through T032)**
