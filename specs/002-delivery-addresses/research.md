# Research: Delivery Addresses

**Feature**: `002-delivery-addresses` | **Date**: 2026-12-01

## R1 — Map SDK (free, CMP Android + iOS)

**Decision**: Use **MapLibre Compose** `0.14.0` (pinned to Compose Multiplatform **1.11.x** in this repo) and OpenFreeMap style `https://tiles.openfreemap.org/styles/liberty`.

**Rationale**:
- Free, no API key; OSM-based; Belarus covered
- Official Compose Multiplatform wrapper (Android + iOS)
- Matches FR-018 free/no-paid constraint
- Attribution handled by MapLibre/OpenFreeMap requirements
- Versions ≥0.15 pull Compose 1.12 + Lifecycle 2.11 and require AGP 9.1 / compileSdk 37 — incompatible with current AGP 8.13.2 / CMP 1.11.1 without a stack bump

**Alternatives considered**:
| Option | Why rejected |
|--------|----------------|
| Google Maps / Places | Paid / ToS; not “free” for product goal |
| Apple MapKit only | Not shared CMP; Android gap |
| WebView + MapLibre GL JS | Worse UX, dual maintenance |
| osmdroid / expect-actual native maps | More glue; MapLibre Compose already shared |

**Implementation notes**:
- Pin: map click + draggable marker; camera follows selection
- GPS/Minsk open: move camera/pin only — **do not** reverse-geocode until user tap/drag or suggestion (spec clarification)
- iOS: ensure linker flags per MapLibre Compose docs (`-lc++`, `-lz`, frameworks…); deployment ≥15.5 (project is 17)

## R2 — Geocoding / suggestions (Belarus-only)

**Decision**: **Photon** public API `https://photon.komoot.io` via existing **Ktor** client.

| Operation | Endpoint | Key params |
|-----------|----------|------------|
| Suggestions / forward | `GET /api/` | `q`, `countrycode=BY`, `limit` (e.g. 5–8), optional `lat`/`lon` bias, `lang=ru` when supported |
| Reverse | `GET /reverse` | `lat`, `lon`, then validate country is BY |

**Rationale**: Built for as-you-type; country filter; no key; fair-use OK for v1; maps cleanly to Ktor in `:core:data`.

**Alternatives considered**:
| Option | Why rejected |
|--------|----------------|
| Nominatim public | No autocomplete; stricter usage policy |
| MapTiler / Google Geocoding | Key + paid tiers |
| Self-hosted Photon | Out of scope v1 (spec non-goal) |

**Mapping Photon → domain**:
- `city` ← `city` / `locality` / `district` fallbacks as needed
- `street` ← `street` or `name` when type is street
- `house` ← `housenumber`
- `building` ← leave null unless a clear OSM property exists (optional; do not invent)
- Reject if country ≠ BY / missing after filter
- Incomplete required fields → draft not savable (FR-006)

**Fair use**: Debounce ~300ms; cancel in-flight on newer query; User-Agent identifying the app; document that heavy prod traffic may need self-host later.

## R3 — Local persistence

**Decision**: **SQLDelight** table `delivery_address` (constitution DB). Drop unused `meta` placeholder only if unused elsewhere — keep `meta` for now (YAGNI: don’t delete unless blocking).

**Rationale**: Separate columns match FR-008; reactive queries for Home/list; already wired with drivers.

**Alternatives considered**: DataStore JSON blob (weaker querying/invariants); multiplatform Settings (same).

**Defaults locked in plan** (clarify deferred items):
- List order: **newest first** (`created_at_epoch_ms DESC`, then `id DESC`)
- Delete-active “next”: next row in that visible order; else first remaining
- Delete: **immediate** (no confirm dialog in v1) — can add later
- Dedup: normalize trim + case-fold on city/street/house/building; empty building ≡ empty

## R4 — Device location

**Decision**: Domain port `DeviceLocationProvider` implemented in `:core:data` androidMain/iosMain (Fused/LocationManager or simple last/current fix). Permission request from picker UI layer / small platform helper.

**Rationale**: Keeps SDK types out of domain/feature business logic; matches expect/actual guidance for true platform APIs.

**Behavior**: On picker open, request/read location once; on success center map; on deny/timeout center **Minsk** (`27.5615`, `53.9045` approx.); **never** auto-fill address fields from this step.

## R5 — Module & navigation shape

**Decision**:
- New `:feature:addresses` (list + picker Stores/Screens)
- Update `:feature:home` to observe active address + navigate to list
- Routes: `home` → `addressList` → `addressPicker`; Save / select-active **pop to `home`**

**Rationale**: Matches existing feature-module pattern; Home stays shell; addresses cohesion in one module.

## R6 — Home empty / at-limit UX

**Decision**:
- 0 addresses: list empty state CTA → picker
- At 10: hide/disable add; Save path also guards with message
- After delete last: empty state on list; Home clears current address line

## R7 — Constitution / dependency risk

**Decision**: Document MapLibre as additive map concern in plan Constitution Check; pin version in `libs.versions.toml`; do not replace Navigation/Coil/etc.

**Risk**: MapLibre Compose still Beta — pin version; smoke-test both platforms in quickstart.
