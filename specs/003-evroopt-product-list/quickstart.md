# Quickstart / Validation: Evroopt Product List

**Feature**: `003-evroopt-product-list` | **Date**: 2026-12-01

Manual end-to-end checks after implementation. Details: [data-model.md](./data-model.md), [contracts/](./contracts/), [research.md](./research.md).

## Prerequisites

- JDK for Gradle; Android emulator or device; Xcode Simulator for iOS
- Network access to `eda.yandex.by` (Belarus retail consumer API)

## Build / run

```bash
# Android
./gradlew :composeApp:installDebug

# iOS — open iosApp in Xcode and Run (Simulator)
```

## Scenario A — Open catalog from Home (P1)

1. Launch app → **Home**.
2. Tap **Евроопт** (catalog) button → **Catalog** screen opens.
3. Loading indicator shows, then product cards appear.
4. Each visible card has name, price (or «Цена недоступна»), and image or placeholder.

**Pass**: FR-001–FR-005, SC-001, SC-004.

## Scenario B — Infinite scroll (P2)

1. From Catalog with products loaded, scroll near the bottom.
2. “Loading more” affordance appears; more products append.
3. Continue until end; no further requests / no crash.

**Pass**: FR-006–FR-008, SC-002.

## Scenario C — First-load error + retry (P3)

1. Disable network (airplane mode) before opening Catalog.
2. Open Catalog → error + Retry (not a fake empty list).
3. Re-enable network → Retry → products load.

**Pass**: FR-009, SC-003.

## Scenario D — Load-more error keeps list (P2/P3)

1. Load first page successfully.
2. Disable network; scroll to trigger load-more.
3. Existing cards remain; retry control for more items works after network returns.

**Pass**: FR-010, SC-005.

## Scenario E — Both platforms (smoke)

1. Repeat Scenario A on Android and iOS builds.

**Pass**: FR-015, SC-006.

## Optional API smoke (without app)

```bash
curl -sS -X POST 'https://eda.yandex.by/api/v2/menu/goods' \
  -H 'Content-Type: application/json' -H 'x-platform: desktop' \
  -d '{"slug":"evroopt","latitude":53.93302,"longitude":27.472979}' | head -c 400

curl -sS -X POST 'https://eda.yandex.by/api/v2/menu/goods/get-categories' \
  -H 'Content-Type: application/json' -H 'x-platform: desktop' \
  -d '{"slug":"evroopt","latitude":53.93302,"longitude":27.472979,"categories":[{"id":19280,"min_items_count":1,"max_items_count":5}]}'
```

Expect category list / product items with `name`, `decimalPrice`, `picture.url`.
