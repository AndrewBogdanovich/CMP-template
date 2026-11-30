# Quickstart / Validation: Delivery Addresses

**Feature**: `002-delivery-addresses` | **Date**: 2026-12-01

Manual end-to-end checks after implementation. Details: [data-model.md](./data-model.md), [contracts/](./contracts/).

## Prerequisites

- JDK for Gradle; Android emulator or device; Xcode Simulator for iOS
- Network access (OpenFreeMap tiles + Photon)
- Location permission available to grant/deny for GPS scenarios

## Build / run

```bash
# Android
./gradlew :composeApp:installDebug

# iOS — open iosApp in Xcode and Run (Simulator), or existing embedAndSign flow
```

## Scenario A — First save via search (P1)

1. Launch app → **Home** (no current address / placeholder).
2. Tap address entry → **Address list** empty → CTA opens **Picker**.
3. Deny or ignore precise GPS → map near **Minsk**; fields empty.
4. Type a Belarus street (e.g. Минск, пр-т Независимости) → suggestions appear.
5. Pick a suggestion with city+street+house → pin moves; fields display-only filled.
6. Save → land on **Home** with «текущий адрес: …».
7. Kill app / relaunch → same current address.

**Pass**: SC-001 / SC-002 path; persistence.

## Scenario B — Map tap / drag (P1)

1. From list → Add → Picker.
2. Tap map or drag pin inside Belarus → reverse fills fields when possible.
3. If house missing → Save disabled; move/search until complete.
4. Save → Home updated.

**Pass**: FR-004, FR-006, FR-019.

## Scenario C — Switch active (P2)

1. Save a second distinct address.
2. Home → list → select the other address → returns **Home** with updated current line.
3. Relaunch → active preserved.

**Pass**: FR-012, FR-026, SC-003.

## Scenario D — Delete rules (P3)

1. With 2+ addresses, delete inactive → active unchanged; stay on list.
2. Delete active → next/first becomes active.
3. Delete last → empty list CTA; Home clears current address.

**Pass**: FR-013–015.

## Scenario E — Limits & dedup

1. Attempt 11th unique save → blocked with message.
2. Save identical city/street/house/building → no extra row; existing activated; Home shows it.

**Pass**: FR-009, FR-017, SC-005.

## Scenario F — Outside BY / offline

1. Pan/resolve outside Belarus if possible → reject; cannot Save.
2. Airplane mode: list still opens/switches; search/tiles/reverse show recoverable error.

**Pass**: FR-005; offline edge case.

## Automated (optional smoke)

```bash
./gradlew :core:data:testDebugUnitTest :feature:addresses:testDebugUnitTest
# plus commonTest tasks once wired for repository/store rules
```

Focus unit coverage: limit, single-active transaction, delete succession, dedup normalization.
