# Implementation Plan: Delivery Addresses

**Branch**: `002-delivery-addresses` | **Date**: 2026-12-01 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/002-delivery-addresses/spec.md`

## Summary

Add local Belarus delivery-address management to Food App: minimal Home shows «текущий адрес» and opens an address list/switcher; from there users open a map+search picker (MapLibre Compose + OpenFreeMap tiles, Photon geocoding with `countrycode=BY`), save up to 10 addresses in SQLDelight with exactly one active, delete/switch with navigation back to Home. No auth/cloud. Architecture follows existing Clean Architecture modules (`:feature:home` + new `:feature:addresses`, domain contracts, `:core:data` impls).

## Technical Context

**Language/Version**: Kotlin 2.4.x (CMP), Swift host unchanged except plist/permissions if needed  

**Primary Dependencies**: Compose Multiplatform 1.11.x, Material 3, MVIKotlin, Koin, Ktor Client, SQLDelight, Navigation Compose; **new**: MapLibre Compose (`org.maplibre.compose:maplibre-compose` **0.14.0**, CMP 1.11-compatible); Photon HTTP API via existing Ktor; OpenFreeMap style `https://tiles.openfreemap.org/styles/liberty`  

**Storage**: SQLDelight `delivery_address` table (local device only); DataStore unused for addresses  

**Testing**: commonTest unit tests for repository/store rules (limit 10, single active, dedup, delete succession); manual Android + iOS device/simulator validation per [quickstart.md](./quickstart.md)  

**Target Platform**: Android (minSdk 24) + iOS 17+ (MapLibre Compose requires iOS ≥15.5; project already 17)  

**Project Type**: Compose Multiplatform mobile app  

**Performance Goals**: Debounced search (~300ms); UI settles on latest geocode request; switch active → Home under 5s (SC-003); Save path under 2 minutes first-run (SC-001)  

**Constraints**: Free map/geocode only; Belarus-only; offline list/switch; display-only address fields; max 10 addresses; YAGNI — no edit-in-place, apartment fields, zones, self-hosted Photon  

**Scale/Scope**: 3 screens (Home update, AddressList, AddressPicker); ≤10 rows; one feature module + domain/data wiring  

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Gate | Status | Notes |
|------|--------|-------|
| SDD artifacts exist (spec → plan) | PASS | This plan + research/data-model/contracts/quickstart |
| Clean Architecture boundaries | PASS | `:feature:*` → domain/ui only; repos in data; no feature→data |
| Stack constraints | PASS | Keep Koin/Ktor/SQLDelight/MVIKotlin; MapLibre is **new concern** (maps), not a replacement for an existing constitution library |
| SOLID / one Store per screen | PASS | HomeStore, AddressListStore, AddressPickerStore |
| YAGNI / KISS | PASS | No edit flow; thin use cases only if shared; map in feature UI |
| Human-readable / package | PASS | `com.pp.food.app` |

**Post-design re-check**: PASS — design keeps UI→Domain←Data; MapLibre confined to feature presentation; Photon DTO mapping stays in `:core:data`; location via domain port + platform impl in data.

## Project Structure

### Documentation (this feature)

```text
specs/002-delivery-addresses/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   ├── navigation.md
│   ├── delivery-address-repository.md
│   └── geocoding-api.md
└── tasks.md             # /speckit-tasks — not created here
```

### Source Code (repository root)

```text
feature/addresses/                    # NEW :feature:addresses
├── build.gradle.kts                  # MapLibre Compose deps (common + android runtime)
└── src/commonMain/kotlin/com/pp/food/app/feature/addresses/
    ├── di/AddressesModule.kt
    └── presentation/
        ├── list/AddressListScreen.kt
        ├── list/AddressListStore.kt
        ├── list/AddressListViewModel.kt
        ├── picker/AddressPickerScreen.kt
        ├── picker/AddressPickerStore.kt
        └── picker/AddressPickerViewModel.kt

feature/home/                         # UPDATE — show current address + navigate to list
└── src/commonMain/kotlin/.../home/presentation/
    ├── HomeScreen.kt
    ├── HomeStore.kt
    └── HomeViewModel.kt

core/domain/src/commonMain/kotlin/com/pp/food/app/domain/address/
├── DeliveryAddress.kt
├── GeoPoint.kt
├── AddressSuggestion.kt
├── DeliveryAddressRepository.kt
├── GeocodingRepository.kt
└── DeviceLocationProvider.kt         # port; no Android/iOS types

core/data/
├── src/commonMain/sqldelight/.../DeliveryAddress.sq
├── src/commonMain/kotlin/.../data/address/
│   ├── DeliveryAddressRepositoryImpl.kt
│   ├── GeocodingRepositoryImpl.kt      # Photon via Ktor
│   ├── PhotonDtos.kt / mappers
│   └── DeliveryAddressMapper.kt
├── src/androidMain/.../location/DeviceLocationProvider.android.kt
└── src/iosMain/.../location/DeviceLocationProvider.ios.kt

composeApp/
├── src/commonMain/.../navigation/AppNavHost.kt   # routes: home, addressList, addressPicker
├── src/androidMain/AndroidManifest.xml           # location permissions
└── di / initKoin                                 # register addressesModule

iosApp/iosApp/Info.plist                          # location usage strings; MapLibre linker flags if missing
settings.gradle.kts                               # include :feature:addresses
gradle/libs.versions.toml                         # maplibre-compose version
```

**Structure Decision**: Extend existing multi-module CMP layout. New `:feature:addresses` owns list + picker UI; `:feature:home` stays the shell entry; persistence and Photon live in `:core:data`; ports in `:core:domain`.

## Complexity Tracking

> No constitution violations requiring justification. MapLibre is additive for a new concern (interactive maps) explicitly required by FR-018.
