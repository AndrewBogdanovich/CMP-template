# Quickstart / Validation: Catalog (Evroopt + Evroopt Super)

**Feature**: `003-evroopt-product-list` | **Date**: 2026-12-04

Manual end-to-end checks after implementation. Details: [data-model.md](./data-model.md), [contracts/](./contracts/), [research.md](./research.md).

## Prerequisites

- JDK for Gradle; Android emulator or device; Xcode Simulator for iOS
- Network access to `eda.yandex.by`
- At least one saved **active** delivery address (feature `002`) for product-list scenarios

## Build / run

```bash
# Android
./gradlew :composeApp:installDebug

# iOS — open iosApp in Xcode and Run (Simulator)
```

## Scenario A — Catalog home store cards (P1)

1. Launch app → **Home**.
2. Tap Catalog entry → **Catalog home** shows two cards: **Евроопт**, **Евроопт Супер**.
3. Back returns to Home.

**Pass**: FR-001, FR-002.

## Scenario B — Open store with active address (P1)

1. Ensure an active Belarus delivery address is set on Home.
2. Catalog home → tap **Евроопт** → product list loads (loading → cards with name, price, image/placeholder).
3. Back → tap **Евроопт Супер** → independent product list for that store.

**Pass**: FR-003–FR-008, SC-001, SC-004, SC-008.

## Scenario C — No active address (P1)

1. Remove / clear active address (or use fresh install with none).
2. Open Catalog → tap a store card.
3. Address-required message is shown; **no** product grid from a hidden hardcoded location.

**Pass**: FR-005, SC-007.

## Scenario D — Infinite scroll (P2)

1. With address + store list loaded, scroll near the bottom.
2. “Loading more” appears; more products append for the **same** store.
3. Continue until end; no crash / no duplicate runaway pages.

**Pass**: FR-009–FR-011, SC-002.

## Scenario E — First-load error + retry (P3)

1. Disable network before opening a store (with address present).
2. Open store → error + Retry.
3. Re-enable network → Retry → products load.

**Pass**: FR-012, SC-003.

## Scenario F — Load-more error keeps list (P2/P3)

1. Load first page successfully.
2. Disable network; trigger load-more.
3. Existing cards remain; retry works after network returns.

**Pass**: FR-013, SC-005.

## Scenario G — Both platforms (smoke)

1. Repeat Scenarios A–B on Android and iOS.

**Pass**: FR-018, SC-006.

## Optional API smoke (without app)

```bash
# Place metadata
curl -sS 'https://eda.yandex.by/api/v2/catalog/evroopt' -H 'x-platform: desktop' | head -c 400
curl -sS 'https://eda.yandex.by/api/v2/catalog/evroopt_super' -H 'x-platform: desktop' | head -c 400

# Categories + sample items (replace lat/lon with a real Minsk address)
LAT=53.9
LON=27.56

curl -sS -X POST 'https://eda.yandex.by/api/v2/menu/goods' \
  -H 'Content-Type: application/json' -H 'x-platform: desktop' \
  -d "{\"slug\":\"evroopt\",\"latitude\":$LAT,\"longitude\":$LON}" | head -c 400

curl -sS -X POST 'https://eda.yandex.by/api/v2/menu/goods/get-categories' \
  -H 'Content-Type: application/json' -H 'x-platform: desktop' \
  -d "{\"slug\":\"evroopt_super\",\"latitude\":$LAT,\"longitude\":$LON,\"categories\":[{\"id\":44008,\"min_items_count\":1,\"max_items_count\":5}]}"
```

Expect place names for both slugs; category lists; product items with `name`, `decimalPrice`, `picture.url`.
